package com.example.utcclock;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

/**
 * The only place that talks to AlarmManager.
 *
 * setAlarmClock() is what makes the system show the alarm icon in the status
 * bar. The icon is owned by the system; this app does not keep a service or a
 * persistent notification alive for it.
 */
final class AlarmScheduler {

    static final String ACTION_ALARM = "com.example.utcclock.ACTION_ALARM";
    private static final String PREFS = "utc_clock";
    private static final String KEY_ALARM_EPOCH = "alarm_epoch";
    private static final int REQUEST_ALARM = 100;
    private static final int REQUEST_SHOW = 101;

    private AlarmScheduler() {
    }

    static boolean canScheduleExactAlarms(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return true;
        }
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        return am != null && am.canScheduleExactAlarms();
    }

    @SuppressLint("ApplySharedPref")
    static boolean schedule(Context context, long triggerAtMillis) {
        Context app = context.getApplicationContext();
        AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        if (am == null) {
            return false;
        }
        if (!canScheduleExactAlarms(app)) {
            return false;
        }

        PendingIntent operation = operation(app, PendingIntent.FLAG_UPDATE_CURRENT);
        // Tapping the status-bar alarm icon opens the app, not the ringing
        // screen. The ringing screen is the alarm's operation PendingIntent.
        PendingIntent show = PendingIntent.getActivity(
                app,
                REQUEST_SHOW,
                new Intent(app, MainActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        try {
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(triggerAtMillis, show), operation);
        } catch (SecurityException e) {
            return false;
        }

        prefs(app).edit().putLong(KEY_ALARM_EPOCH, triggerAtMillis).commit();
        return true;
    }

    static void cancel(Context context) {
        Context app = context.getApplicationContext();
        AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            PendingIntent operation = operation(app, PendingIntent.FLAG_NO_CREATE);
            if (operation != null) {
                am.cancel(operation);
                operation.cancel();
            }
        }
        app.stopService(new Intent(app, AlarmService.class));
        clearSaved(app);
    }

    static long getSavedAlarm(Context context) {
        return prefs(context.getApplicationContext()).getLong(KEY_ALARM_EPOCH, 0L);
    }

    static void clearSaved(Context context) {
        prefs(context.getApplicationContext()).edit().remove(KEY_ALARM_EPOCH).apply();
    }

    static void requestExactAlarmPermission(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return;
        }
        Intent intent = new Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.parse("package:" + activity.getPackageName()));
        try {
            activity.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(activity, R.string.exact_alarm_settings_missing,
                    Toast.LENGTH_LONG).show();
        }
    }

    private static PendingIntent operation(Context context, int extraFlags) {
        Intent intent = new Intent(context, AlarmReceiver.class)
                .setAction(ACTION_ALARM);
        return PendingIntent.getBroadcast(
                context,
                REQUEST_ALARM,
                intent,
                extraFlags | PendingIntent.FLAG_IMMUTABLE);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
