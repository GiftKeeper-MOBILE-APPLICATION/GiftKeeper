package com.giftkeeper.data;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.Locale;
import java.util.UUID;

public final class SettingsManager {
    public static final int DEFAULT_DAYS = 7;
    private static final String NOTIFICATIONS = "notifications";
    private static final String LEAD_DAYS = "leadDays";
    private final SharedPreferences preferences;
    private final MutableLiveData<Snapshot> changes;
    private final SharedPreferences.OnSharedPreferenceChangeListener listener;

    public SettingsManager(Context context) {
        preferences = context.getSharedPreferences("giftkeeper", Context.MODE_PRIVATE);
        changes = new MutableLiveData<>(snapshot());
        listener = (prefs, key) -> changes.setValue(snapshot());
        preferences.registerOnSharedPreferenceChangeListener(listener);
    }

    public Snapshot snapshot() {
        int leadDays = preferences.getInt(LEAD_DAYS, DEFAULT_DAYS);
        if (leadDays < 0 || leadDays > 30) leadDays = DEFAULT_DAYS;
        return new Snapshot(preferences.getBoolean(NOTIFICATIONS, false), leadDays);
    }

    public LiveData<Snapshot> changes() { return changes; }

    public String profileId() {
        String id = preferences.getString("profileId", null);
        if (id == null) {
            id = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
            preferences.edit().putString("profileId", id).apply();
        }
        return id;
    }
    public void setNotifications(boolean enabled) {
        preferences.edit().putBoolean(NOTIFICATIONS, enabled).apply();
    }
    public void setLeadDays(int days) {
        if (days < 0 || days > 30) throw new IllegalArgumentException("Lead days must be 0–30");
        preferences.edit().putInt(LEAD_DAYS, days).apply();
    }

    public static final class Snapshot {
        public final boolean notifications;
        public final int leadDays;

        Snapshot(boolean notifications, int leadDays) {
            this.notifications = notifications;
            this.leadDays = leadDays;
        }
    }
}
