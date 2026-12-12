package com.giftkeeper.scheduling;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.giftkeeper.GiftKeeperApp;
import java.util.concurrent.ExecutionException;

public final class ReminderWorker extends Worker {
    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters parameters) {
        super(context, parameters);
    }

    @NonNull @Override public Result doWork() {
        ReminderScheduler scheduler = ((GiftKeeperApp) getApplicationContext()).reminders;
        try {
            if (getInputData().getKeyValueMap().isEmpty()) {
                scheduler.reconcile();
                return Result.success();
            }
            return scheduler.deliver(getInputData());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return Result.retry();
        } catch (RuntimeException | ExecutionException failure) {
            Log.e("GiftReminder", "Reminder worker failed", failure);
            return Result.retry();
        }
    }
}
