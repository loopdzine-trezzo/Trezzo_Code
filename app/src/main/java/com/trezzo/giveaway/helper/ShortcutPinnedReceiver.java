package com.trezzo.giveaway.helper;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class ShortcutPinnedReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // Shortcut successfully added
        Toast.makeText(context, "Shortcut created successfully!", Toast.LENGTH_SHORT).show();
    }
}