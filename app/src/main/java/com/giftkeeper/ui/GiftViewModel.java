package com.giftkeeper.ui;

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MediatorLiveData;
import com.giftkeeper.GiftKeeperApp;
import com.giftkeeper.data.GiftDatabase.*;
import com.giftkeeper.domain.ReminderManager;
import java.text.Collator;
import java.time.LocalDate;
import java.util.*;
import static com.giftkeeper.domain.ReminderManager.*;

public final class GiftViewModel extends AndroidViewModel {
    final GiftKeeperApp app;
    final MediatorLiveData<Dashboard> dashboard = new MediatorLiveData<>();

    public GiftViewModel(@NonNull Application application) {
        super(application);
        app = (GiftKeeperApp) application;
        dashboard.addSource(app.repository.contacts(), contacts -> update());
        dashboard.addSource(app.settings.changes(), options -> update());
        dashboard.addSource(app.date(), date -> update());
    }

    private void update() {
        List<ContactDetails> contacts = app.repository.contacts().getValue();
        if (contacts == null) return;
        LocalDate today = app.date().getValue();
        if (today == null) today = LocalDate.now();
        int leadDays = app.settings.snapshot().leadDays;
        Dashboard result = new Dashboard(today, contacts);
        for (ContactDetails details : contacts) {
            Wish best = topWish(details);
            for (Event event : details.events) {
                LocalDate day = date(event, today);
                if (day == null) continue;
                long days = daysUntil(today, day);
                Reminder item = new Reminder(details.contact, event, day, days,
                        days >= 0 && thisWeek(today, day), best);
                if (upcoming(days, leadDays)) result.upcoming.add(item);
                if (days < 0) result.expired.add(item);
            }
        }
        Comparator<Reminder> names = Comparator.comparing(item -> item.contact.name,
                Collator.getInstance(Locale.SIMPLIFIED_CHINESE));
        names = names.thenComparingLong(item -> item.event.eventId);
        result.upcoming.sort(Comparator.comparingLong((Reminder item) -> item.days).thenComparing(names));
        result.expired.sort(Comparator.comparing((Reminder item) -> item.day).reversed().thenComparing(names));
        dashboard.setValue(result);
    }

    static LocalDate date(Event event, LocalDate today) {
        LocalDate day = null;
        if (event.recurrence == Event.ANNUAL || event.recurrence == Event.ONCE) {
            day = ReminderManager.occurrence(event.dateValue, event.recurrence == Event.ANNUAL, today);
        }
        if (day == null) Log.w("GiftKeeper", "Invalid date for event " + event.eventId);
        return day;
    }

    static Wish topWish(ContactDetails details) {
        return details.wishes.stream().filter(wish -> wish.status == Wish.OPEN)
                .min(Comparator.comparingInt((Wish wish) -> wish.priority).reversed()
                        .thenComparingLong(wish -> wish.wishId)).orElse(null);
    }

    static final class Dashboard {
        final LocalDate today;
        final List<ContactDetails> contacts;
        final List<Reminder> upcoming = new ArrayList<>();
        final List<Reminder> expired = new ArrayList<>();

        Dashboard(LocalDate today, List<ContactDetails> contacts) {
            this.today = today;
            this.contacts = contacts;
        }
    }

    static final class Reminder {
        final Contact contact;
        final Event event;
        final LocalDate day;
        final long days;
        final boolean thisWeek;
        final Wish wish;

        Reminder(Contact contact, Event event, LocalDate day, long days, boolean thisWeek, Wish wish) {
            this.contact = contact;
            this.event = event;
            this.day = day;
            this.days = days;
            this.thisWeek = thisWeek;
            this.wish = wish;
        }
    }
}
