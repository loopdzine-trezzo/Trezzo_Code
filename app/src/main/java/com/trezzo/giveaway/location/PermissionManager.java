package com.trezzo.giveaway.location;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.PermissionChecker;

public class PermissionManager {

    private static PermissionManager instance = null;
    private Context context;

    private PermissionManager() {
    }

    public static PermissionManager getInstance(Context context) {
        if (instance == null) {
            instance = new PermissionManager();
        }
        instance.init(context);
        return instance;
    }

    private void init(Context context) {
        this.context = context;
    }

    public boolean checkPermissions(String[] permissions) {
        int size = permissions.length;

        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(context, permission) == PermissionChecker.PERMISSION_DENIED) {
                return false;
            }
        }
        return true;
    }

    public void askPermissions(Activity activity, String[] permissions, int requestCode) {
        ActivityCompat.requestPermissions(activity, permissions, requestCode);
    }

    boolean handlePermissionResult(Activity activity, int requestCode, String[] permissions,
                                   int[] grantResults) {

        if (grantResults.length > 0) {
            boolean areAllPermissionsGranted = true;
            for (int grantResult : grantResults) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    //Toast.makeText(activity, "Permission granted.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(activity, "Permission denied.", Toast.LENGTH_SHORT).show();
                    areAllPermissionsGranted = false;
                    break;
                }
            }
            return areAllPermissionsGranted;
            //showPermissionRational(activity, requestCode);
        }
        return false;
    }

    private void showPermissionRational(Activity activity, int requestCode) {
        if (ActivityCompat.shouldShowRequestPermissionRationale(activity,
                Manifest.permission.ACCESS_FINE_LOCATION)) {
            showMessageOKCancel(
                    (dialog, which) -> askPermissions(activity,
                            new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.CAMERA},
                            requestCode));
            return;
        }
    }

    void showMessageOKCancel(DialogInterface.OnClickListener onClickListener) {
        new AlertDialog.Builder(context)
                .setMessage("You need to allow access to the permission(s)!")
                .setPositiveButton("Ok", onClickListener)
                .setNegativeButton("Cancel", onClickListener)
                .create()
                .show();
    }
}