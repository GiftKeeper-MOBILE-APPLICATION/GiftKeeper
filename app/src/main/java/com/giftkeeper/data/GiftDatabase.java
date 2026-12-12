package com.giftkeeper.data;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.room.*;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import java.util.List;

@Database(entities = {GiftDatabase.Contact.class, GiftDatabase.Event.class,
        GiftDatabase.Wish.class, GiftDatabase.Receipt.class, GiftDatabase.SavedPost.class},
        version = 3, exportSchema = false)
public abstract class GiftDatabase extends RoomDatabase {
    public abstract Records records();

    public static final Migration PROFILE_AND_COLLECTIONS = new Migration(1, 2) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {
            for (String column : new String[]{"mbti", "zodiac", "hometown", "interests"}) {
                db.execSQL("ALTER TABLE contacts ADD COLUMN " + column + " TEXT NOT NULL DEFAULT ''");
            }
            db.execSQL("CREATE TABLE saved_posts (postId TEXT NOT NULL, collection INTEGER NOT NULL, "
                    + "savedAt INTEGER NOT NULL, PRIMARY KEY(postId, collection))");
        }
    };

    public static final Migration MULTIPLE_ANNIVERSARIES = new Migration(2, 3) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE events ADD COLUMN title TEXT NOT NULL DEFAULT ''");
            db.execSQL("DROP INDEX index_events_contactId_type");
            db.execSQL("CREATE INDEX index_events_contactId_type ON events (contactId, type)");
        }
    };

    @Entity(tableName = "contacts")
    public static class Contact {
        @PrimaryKey(autoGenerate = true) public long contactId;
        @NonNull public String name = "";
        @NonNull public String relationship = "";
        @NonNull public String note = "";
        public String avatarPath;
        @ColumnInfo(defaultValue = "''") @NonNull public String mbti = "";
        @ColumnInfo(defaultValue = "''") @NonNull public String zodiac = "";
        @ColumnInfo(defaultValue = "''") @NonNull public String hometown = "";
        @ColumnInfo(defaultValue = "''") @NonNull public String interests = "";
    }

    @Entity(tableName = "events",
            indices = @Index(value = {"contactId", "type"}),
            foreignKeys = @ForeignKey(entity = Contact.class, parentColumns = "contactId",
                    childColumns = "contactId", onDelete = ForeignKey.CASCADE))
    public static class Event {
        public static final int BIRTHDAY = 0, ANNIVERSARY = 1;
        public static final int ANNUAL = 0, ONCE = 1;
        @PrimaryKey(autoGenerate = true) public long eventId;
        public long contactId;
        public int type;
        public int recurrence;
        @NonNull public String dateValue = "";
        @ColumnInfo(defaultValue = "''") @NonNull public String title = "";

        public String displayTitle() {
            if (type == BIRTHDAY) return "生日";
            return title.isEmpty() ? "纪念日" : title;
        }
    }

    @Entity(tableName = "wishes", indices = @Index("contactId"),
            foreignKeys = @ForeignKey(entity = Contact.class, parentColumns = "contactId",
                    childColumns = "contactId", onDelete = ForeignKey.CASCADE))
    public static class Wish {
        public static final int OPEN = 0, ARCHIVED = 1;
        public static final int LOW = 1, MEDIUM = 2, HIGH = 3;
        @PrimaryKey(autoGenerate = true) public long wishId;
        public long contactId;
        @NonNull public String title = "";
        public int status = OPEN;
        public int priority = MEDIUM;
    }

    @Entity(tableName = "reminder_receipts", primaryKeys = {"eventId", "occurrenceDate"},
            foreignKeys = @ForeignKey(entity = Event.class, parentColumns = "eventId",
                    childColumns = "eventId", onDelete = ForeignKey.CASCADE))
    public static class Receipt {
        public long eventId;
        @NonNull public String occurrenceDate = "";
        public long publishedAt;
    }

    @Entity(tableName = "saved_posts", primaryKeys = {"postId", "collection"})
    public static class SavedPost {
        public static final int WISH = 0;
        @NonNull public String postId = "";
        public int collection;
        public long savedAt;
    }

    public static class ContactDetails {
        @Embedded public Contact contact;
        @Relation(parentColumn = "contactId", entityColumn = "contactId")
        public List<Event> events;
        @Relation(parentColumn = "contactId", entityColumn = "contactId")
        public List<Wish> wishes;
    }

    @Dao
    public interface Records {
        @Transaction
        @Query("SELECT * FROM contacts ORDER BY name COLLATE NOCASE, contactId")
        LiveData<List<ContactDetails>> observeContacts();

        @Query("SELECT * FROM contacts WHERE contactId = :id")
        Contact contact(long id);

        @Query("SELECT EXISTS(SELECT 1 FROM contacts WHERE name = :name COLLATE NOCASE AND contactId != :id)")
        boolean hasNamesake(String name, long id);

        @Insert long insert(Contact contact);
        @Update void update(Contact contact);
        @Query("DELETE FROM contacts WHERE contactId = :id")
        void deleteContact(long id);

        @Query("SELECT * FROM events WHERE contactId = :id AND type = 0 LIMIT 1")
        Event birthdayFor(long id);
        @Query("SELECT * FROM events WHERE eventId = :id")
        Event event(long id);
        @Query("SELECT * FROM events")
        List<Event> events();
        @Upsert void save(Event event);
        @Delete void delete(Event event);
        @Query("DELETE FROM events WHERE eventId = :eventId AND contactId = :contactId AND type = 1")
        int deleteAnniversary(long contactId, long eventId);

        @Query("SELECT EXISTS(SELECT 1 FROM wishes WHERE contactId = :id AND title = :title AND status = 0)")
        boolean hasOpenWish(long id, String title);
        @Upsert void save(Wish wish);
        @Delete void delete(Wish wish);

        @Query("SELECT * FROM saved_posts ORDER BY savedAt DESC, postId")
        LiveData<List<SavedPost>> observeSavedPosts();
        @Insert(onConflict = OnConflictStrategy.IGNORE) void insert(SavedPost post);
        @Query("DELETE FROM saved_posts WHERE postId = :postId AND collection = :collection")
        void removeSavedPost(String postId, int collection);

        @Query("SELECT EXISTS(SELECT 1 FROM reminder_receipts WHERE eventId = :id AND occurrenceDate = :day)")
        boolean published(long id, String day);
        @Insert(onConflict = OnConflictStrategy.IGNORE) void insert(Receipt receipt);
    }
}
