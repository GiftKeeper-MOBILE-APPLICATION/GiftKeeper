package com.giftkeeper;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.InvalidationTracker;
import androidx.room.Room;
import com.giftkeeper.data.GiftDatabase;
import com.giftkeeper.data.GiftRepository;
import com.giftkeeper.data.SettingsManager;
import com.giftkeeper.scheduling.ReminderScheduler;
import java.time.LocalDate;
import java.util.Set;

public final class GiftKeeperApp extends Application {
    public GiftRepository repository;
    public SettingsManager settings;
    public ReminderScheduler reminders;
    private final MutableLiveData<LocalDate> date = new MutableLiveData<>();

    @Override public void onCreate() {
        super.onCreate();
        Object dataGate = new Object();
        GiftDatabase database = Room.databaseBuilder(this, GiftDatabase.class, "giftkeeper.db")
                .addMigrations(GiftDatabase.PROFILE_AND_COLLECTIONS, GiftDatabase.MULTIPLE_ANNIVERSARIES).build();
        repository = new GiftRepository(database, dataGate);
        settings = new SettingsManager(this);
        reminders = new ReminderScheduler(this, database.records(), settings, dataGate);
        database.getInvalidationTracker().addObserver(new InvalidationTracker.Observer("events") {
            @Override public void onInvalidated(@NonNull Set<String> tables) {
                reminders.requestRefresh();
            }
        });
        settings.changes().observeForever(snapshot -> reminders.requestRefresh());

        IntentFilter timeChanges = new IntentFilter(Intent.ACTION_DATE_CHANGED);
        timeChanges.addAction(Intent.ACTION_TIME_CHANGED);
        timeChanges.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        timeChanges.addAction(Intent.ACTION_TIME_TICK);
        ContextCompat.registerReceiver(this, new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                if (!Intent.ACTION_TIME_TICK.equals(intent.getAction())
                        || !LocalDate.now().equals(date.getValue())) refreshClock();
            }
        }, timeChanges, ContextCompat.RECEIVER_NOT_EXPORTED);
        refreshClock();
    }

    public LiveData<LocalDate> date() { return date; }

    public void refreshClock() {
        LocalDate today = LocalDate.now();
        if (!today.equals(date.getValue())) date.setValue(today);
        reminders.requestRefresh();
    }
}
