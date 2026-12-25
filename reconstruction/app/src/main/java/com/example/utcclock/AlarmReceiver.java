package com.example.utcclock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Alarm trigger. The system broadcasts this at the exact alarm time; the
 * receiver starts the foreground alarm service, which posts the full-screen
 * notification and plays the alarm tone.
 */
public final class AlarmReceiver extends BroadcastReceiver {

    static final String ACTION_DISMISS = "com.example.utcclock.ACTION_DISMISS";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (AlarmScheduler.ACTION_ALARM.equals(action)) {
            Intent service = new Intent(context.getApplicationContext(), AlarmService.class)
                    .setAction(AlarmScheduler.ACTION_ALARM);
            context.getApplicationContext().startForegroundService(service);
        } else if (ACTION_DISMISS.equals(action)) {
            context.stopService(new Intent(context.getApplicationContext(), AlarmService.class));
            AlarmScheduler.clearSaved(context);
        }
    }
}
