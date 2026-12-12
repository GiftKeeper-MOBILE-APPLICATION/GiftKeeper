package com.giftkeeper.data;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.giftkeeper.data.GiftDatabase.*;
import com.giftkeeper.domain.ReminderManager;
import com.giftkeeper.domain.Zodiac;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

public final class GiftRepository {
    private final GiftDatabase database;
    private final Records records;
    private final LiveData<List<ContactDetails>> contacts;
    private final LiveData<List<SavedPost>> savedPosts;
    private final ExecutorService writes = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Object dataGate;

    public GiftRepository(GiftDatabase database, Object dataGate) {
        this.database = database;
        records = database.records();
        contacts = records.observeContacts();
        savedPosts = records.observeSavedPosts();
        this.dataGate = dataGate;
    }

    public LiveData<List<ContactDetails>> contacts() { return contacts; }
    public LiveData<List<SavedPost>> savedPosts() { return savedPosts; }

    public enum SaveStatus { SAVED, DUPLICATE, FAILED }
    public interface SaveResult { void complete(SaveStatus status); }

    public void saveContact(Contact contact, String birthday, boolean confirmNamesake, SaveResult result) {
        submit(() -> {
            contact.name = contact.name.trim();
            if (contact.name.isEmpty() || (!birthday.isEmpty() && !ReminderManager.isValid(birthday, true))) {
                return SaveStatus.FAILED;
            }
            return database.runInTransaction(() -> {
                long id = contact.contactId;
                Contact old = id == 0 ? null : records.contact(id);
                if (id != 0 && old == null) return SaveStatus.FAILED;
                if (!confirmNamesake && (old == null || !old.name.equals(contact.name))
                        && records.hasNamesake(contact.name, id)) {
                    return SaveStatus.DUPLICATE;
                }
                contact.zodiac = Zodiac.fromBirthday(birthday);
                if (old == null) {
                    id = records.insert(contact);
                } else {
                    contact.avatarPath = old.avatarPath;
                    records.update(contact);
                }
                saveBirthday(id, birthday);
                return SaveStatus.SAVED;
            });
        }, result);
    }

    private void saveBirthday(long contactId, String dateValue) {
        Event event = records.birthdayFor(contactId);
        if (dateValue.isEmpty()) {
            if (event != null) records.delete(event);
            return;
        }
        if (event == null) {
            event = new Event();
            event.contactId = contactId;
            event.type = Event.BIRTHDAY;
        } else if (event.recurrence == Event.ANNUAL && event.dateValue.equals(dateValue)) {
            return;
        }
        event.recurrence = Event.ANNUAL;
        event.dateValue = dateValue;
        records.save(event);
    }

    public void saveAnniversary(long contactId, long eventId, String title, String dateValue,
                                int recurrence, SaveResult result) {
        submit(() -> {
            if ((recurrence != Event.ANNUAL && recurrence != Event.ONCE)
                    || !ReminderManager.isValid(dateValue, recurrence == Event.ANNUAL)) return SaveStatus.FAILED;
            Event event = eventId == 0 ? new Event() : records.event(eventId);
            if (eventId != 0 && (event == null || event.contactId != contactId || event.type != Event.ANNIVERSARY)) {
                return SaveStatus.FAILED;
            }
            event.contactId = contactId;
            event.type = Event.ANNIVERSARY;
            event.title = title.trim();
            event.dateValue = dateValue;
            event.recurrence = recurrence;
            records.save(event);
            return SaveStatus.SAVED;
        }, result);
    }

    public void deleteAnniversary(long contactId, long eventId, SaveResult result) {
        submit(() -> records.deleteAnniversary(contactId, eventId) == 1 ? SaveStatus.SAVED : SaveStatus.FAILED, result);
    }

    public void deleteContact(long id, SaveResult result) { mutate(() -> records.deleteContact(id), result); }
    public void saveWish(Wish wish, SaveResult result) { mutate(() -> records.save(wish), result); }
    public void deleteWish(Wish wish, SaveResult result) { mutate(() -> records.delete(wish), result); }

    public void addGiftWish(long contactId, String title, SaveResult result) {
        mutate(() -> database.runInTransaction(() -> {
            if (records.hasOpenWish(contactId, title)) return;
            Wish wish = new Wish();
            wish.contactId = contactId;
            wish.title = title;
            records.save(wish);
        }), result);
    }

    public void setPostSaved(String postId, int collection, boolean saved, SaveResult result) {
        mutate(() -> {
            if (!saved) {
                records.removeSavedPost(postId, collection);
                return;
            }
            SavedPost post = new SavedPost();
            post.postId = postId;
            post.collection = collection;
            post.savedAt = System.currentTimeMillis();
            records.insert(post);
        }, result);
    }

    private void mutate(Runnable action, SaveResult result) {
        submit(() -> {
            action.run();
            return SaveStatus.SAVED;
        }, result);
    }

    private void submit(Supplier<SaveStatus> action, SaveResult result) {
        writes.execute(() -> {
            SaveStatus status;
            try {
                synchronized (dataGate) {
                    status = action.get();
                }
            } catch (RuntimeException failure) {
                Log.e("GiftRepository", "Write failed", failure);
                status = SaveStatus.FAILED;
            }
            SaveStatus outcome = status;
            main.post(() -> result.complete(outcome));
        });
    }
}
