package com.trezzo.giveaway.notification;

import android.Manifest;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.views.activity.MainActivity;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    private static final String PREFS = "notif_prefs";
    private static final String KEY_LAST_NOTIF = "last_notif_time";
    private static final long DAY_MS = 24L * 60L * 60L * 1000L; // 24 hours

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        // You might receive either notification payload or data payload
        String title = "Notification";
        String body = "You've got a message.";

        if (remoteMessage.getNotification() != null) {
            RemoteMessage.Notification n = remoteMessage.getNotification();
            if (n.getTitle() != null) title = n.getTitle();
            if (n.getBody() != null) body = n.getBody();
        }

        // Prefer data payload overrides
        if (remoteMessage.getData() != null && remoteMessage.getData().size() > 0) {
            if (remoteMessage.getData().containsKey("title")) {
                title = remoteMessage.getData().get("title");
            }
            if (remoteMessage.getData().containsKey("body")) {
                body = remoteMessage.getData().get("body");
            }
        }

        // Enforce "1 notification per day" on the device
        SharedPreferences prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long last = prefs.getLong(KEY_LAST_NOTIF, 0);
        long now = System.currentTimeMillis();

        if (now - last < DAY_MS) {
            // Already shown within 24 hours -> ignore
            return;
        }

        // Update last shown time
        prefs.edit().putLong(KEY_LAST_NOTIF, now).apply();

        // Build and show notification
        showNotification(title, body);
    }

    private void showNotification(String title, String body) {
        Context ctx = getApplicationContext();

        Intent intent = new Intent(ctx, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            pendingIntent = PendingIntent.getActivity(ctx, 0, intent, PendingIntent.FLAG_MUTABLE);
        } else {
            pendingIntent = PendingIntent.getActivity(ctx, 0, intent, PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, NotificationHelper.MISC_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification) // replace with your icon
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        Notification notification = builder.build();

        NotificationManagerCompat nm = NotificationManagerCompat.from(ctx);

        // Check POST_NOTIFICATIONS permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                // Permission not granted — do not show notification
                return;
            }
        }

        nm.notify(1001, notification);
    }

    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        // Send token to your server if needed
    }
}
