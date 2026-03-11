package com.trezzo.giveaway.notification;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

public class NotificationHelper {
    public static final String MISC_CHANNEL_ID = "misc_channel";
    public static final String MISC_CHANNEL_NAME = "Miscellaneous";

    public static void createMiscChannel(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;

            NotificationChannel channel = new NotificationChannel(
                    MISC_CHANNEL_ID,
                    MISC_CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("General miscellaneous notifications.");
            nm.createNotificationChannel(channel);
        }
    }
}