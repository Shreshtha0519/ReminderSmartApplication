package com.example.smartreminderapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class ReminderWorker extends Worker {

    private static final String CHANNEL_ID = "reminder_channel_65";

    // Roll No. 65: last digit = 5 → "Alert: You have a pending reminder"
    private static final String NOTIFICATION_MESSAGE = "Alert: You have a pending reminder";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        DatabaseHelper db = new DatabaseHelper(getApplicationContext());
        int count = db.getReminderCount();

        if (count > 0) {
            sendNotification(count);
        }
        return Result.success();
    }

    private void sendNotification(int count) {
        NotificationManager manager =
                (NotificationManager) getApplicationContext()
                        .getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Reminder Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                getApplicationContext(), CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Smart Reminder - Roll No. 65")
                .setContentText(NOTIFICATION_MESSAGE)
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText(NOTIFICATION_MESSAGE + "\nYou have "
                                + count + " reminder(s)."))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        manager.notify(65, builder.build());
    }
}