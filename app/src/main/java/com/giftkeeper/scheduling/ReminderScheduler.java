package com.giftkeeper.scheduling;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import androidx.core.content.ContextCompat;
import androidx.work.*;
import com.giftkeeper.R;
import com.giftkeeper.data.GiftDatabase.*;
import com.giftkeeper.data.SettingsManager;
import com.giftkeeper.domain.ReminderManager;
import com.giftkeeper.ui.MainActivity;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ReminderScheduler {
    public static final String CHANNEL = "important_dates";
    private static final String DAILY = "reminder.daily";
    private static final String EVENT_WORK = "reminder.event";
    private static final String KEY_EVENT = "eventId", KEY_SIG = "signature";
    private static final String PREFIX = "date/";
    private static final int NOTIFICATION_ID = 1;
    private static final List<WorkInfo.State> ACTIVE =
            Arrays.asList(WorkInfo.State.ENQUEUED, WorkInfo.State.RUNNING, WorkInfo.State.BLOCKED);

    private final Context context;
    private final Records records;
    private final SettingsManager settings;
    private final Object dataGate;
    private final WorkManager work;
    private final NotificationManager notifications;
    private final ExecutorService refreshQueue = Executors.newSingleThreadExecutor();
    private final AtomicBoolean pending = new AtomicBoolean();

    public ReminderScheduler(Context context, Records records, SettingsManager settings, Object dataGate) {
        this.context = context;
        this.records = records;
        this.settings = settings;
        this.dataGate = dataGate;
        work = WorkManager.getInstance(context);
        notifications = context.getSystemService(NotificationManager.class);
        notifications.createNotificationChannel(new NotificationChannel(
                CHANNEL, "重要日期提醒", NotificationManager.IMPORTANCE_DEFAULT));
    }

    public boolean needsPermission() {
        return Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED;
    }

    public boolean appNotificationsAllowed() { return notifications.areNotificationsEnabled(); }

    public boolean channelAllowed() {
        NotificationChannel channel = notifications.getNotificationChannel(CHANNEL);
        return channel != null && channel.getImportance() != NotificationManager.IMPORTANCE_NONE;
    }

    private boolean allowed() {
        return settings.snapshot().notifications && !needsPermission()
                && appNotificationsAllowed() && channelAllowed();
    }

    public void requestRefresh() {
        if (!pending.compareAndSet(false, true)) return;
        refreshQueue.execute(() -> {
            pending.set(false);
            try {
                reconcile();
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException | ExecutionException failure) {
                Log.e("GiftReminder", "Reconciliation failed", failure);
            }
        });
    }

    void reconcile() throws ExecutionException, InterruptedException {
        synchronized (dataGate) {
            if (!allowed()) {
                cancelStaleNotifications(Collections.emptySet());
                await(work.cancelAllWorkByTag(EVENT_WORK));
                await(work.cancelUniqueWork(DAILY));
                return;
            }

            await(work.enqueueUniquePeriodicWork(DAILY, ExistingPeriodicWorkPolicy.KEEP,
                    new PeriodicWorkRequest.Builder(ReminderWorker.class, 1, TimeUnit.DAYS)
                            .setInitialDelay(1, TimeUnit.DAYS).build()));
            ZonedDateTime now = ZonedDateTime.now();
            int leadDays = settings.snapshot().leadDays;
            Map<String, Plan> jobs = new HashMap<>();
            Set<String> validNotifications = new HashSet<>();
            for (Event event : records.events()) {
                Plan plan = plan(event, now, leadDays);
                if (plan == null) continue;
                validNotifications.add(plan.tag());
                if (!records.published(event.eventId, plan.day.toString())) jobs.put(plan.name(), plan);
            }
            cancelStaleNotifications(validNotifications);

            WorkQuery query = WorkQuery.Builder.fromTags(Collections.singletonList(EVENT_WORK))
                    .addStates(ACTIVE).build();
            for (WorkInfo info : work.getWorkInfos(query).get()) {
                String name = null;
                for (String tag : info.getTags()) {
                    if (tag.startsWith(PREFIX)) name = tag;
                }
                Plan desired = jobs.get(name);
                if (desired == null) {
                    await(work.cancelWorkById(info.getId()));
                } else if (info.getTags().contains(desired.signature())) {
                    jobs.remove(name);
                }
            }
            for (Plan plan : jobs.values()) {
                long delay = Math.max(0, Duration.between(Instant.now(), plan.trigger).toMillis());
                Data data = new Data.Builder().putLong(KEY_EVENT, plan.event.eventId)
                        .putString(KEY_SIG, plan.signature()).build();
                OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(ReminderWorker.class)
                        .setInitialDelay(delay, TimeUnit.MILLISECONDS).setInputData(data)
                        .addTag(EVENT_WORK).addTag(plan.name()).addTag(plan.signature()).build();
                await(work.enqueueUniqueWork(plan.name(), ExistingWorkPolicy.REPLACE, request));
            }
        }
    }

    ListenableWorker.Result deliver(Data input) {
        synchronized (dataGate) {
            if (!allowed()) {
                requestRefresh();
                return ListenableWorker.Result.success();
            }
            Event event = records.event(input.getLong(KEY_EVENT, 0));
            ZonedDateTime now = ZonedDateTime.now();
            int leadDays = settings.snapshot().leadDays;
            Plan plan = event == null ? null : plan(event, now, leadDays);
            if (plan == null || !plan.signature().equals(input.getString(KEY_SIG))) {
                requestRefresh();
                return ListenableWorker.Result.success();
            }
            String day = plan.day.toString();
            if (records.published(event.eventId, day)) return ListenableWorker.Result.success();
            if (now.toInstant().isBefore(plan.trigger)) return ListenableWorker.Result.retry();
            long days = ReminderManager.daysUntil(now.toLocalDate(), plan.day);
            if (!ReminderManager.upcoming(days, leadDays)) return ListenableWorker.Result.success();
            if (!allowed() || leadDays != settings.snapshot().leadDays) {
                requestRefresh();
                return ListenableWorker.Result.success();
            }

            Intent intent = new Intent(context, MainActivity.class)
                    .setData(Uri.parse("giftkeeper://reminder/" + event.contactId + "/" + plan.tag()))
                    .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent tap = PendingIntent.getActivity(context, 0, intent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            Notification notification = new Notification.Builder(context, CHANNEL)
                    .setSmallIcon(R.drawable.ic_gift)
                    .setContentTitle(event.displayTitle() + "提醒")
                    .setContentText(ReminderManager.label(days) + " · " + day)
                    .setOnlyAlertOnce(true)
                    .setVisibility(Notification.VISIBILITY_PRIVATE)
                    .setAutoCancel(true)
                    .setContentIntent(tap).build();
            notifications.notify(plan.tag(), NOTIFICATION_ID, notification);

            Receipt receipt = new Receipt();
            receipt.eventId = event.eventId;
            receipt.occurrenceDate = day;
            receipt.publishedAt = System.currentTimeMillis();
            records.insert(receipt);
            return ListenableWorker.Result.success();
        }
    }

    private void cancelStaleNotifications(Set<String> valid) {
        for (StatusBarNotification notification : notifications.getActiveNotifications()) {
            String tag = notification.getTag();
            if (tag != null && tag.startsWith(PREFIX) && !valid.contains(tag)) {
                notifications.cancel(tag, notification.getId());
            }
        }
    }

    private static Plan plan(Event event, ZonedDateTime now, int leadDays) {
        if (event.recurrence != Event.ANNUAL && event.recurrence != Event.ONCE) return null;
        LocalDate day = ReminderManager.occurrence(event.dateValue,
                event.recurrence == Event.ANNUAL, now.toLocalDate());
        if (day == null) {
            Log.w("GiftReminder", "Invalid date for event " + event.eventId);
            return null;
        }
        if (day.isBefore(now.toLocalDate())) return null;
        return new Plan(event, day, ReminderManager.trigger(day, leadDays, now.getZone()));
    }

    private static void await(Operation operation) throws InterruptedException, ExecutionException {
        operation.getResult().get();
    }

    private static final class Plan {
        final Event event;
        final LocalDate day;
        final Instant trigger;

        Plan(Event event, LocalDate day, Instant trigger) {
            this.event = event;
            this.day = day;
            this.trigger = trigger;
        }

        String name() { return PREFIX + event.eventId; }
        String tag() { return name() + "/" + day; }
        String signature() { return day + "@" + trigger.toEpochMilli(); }
    }
}
