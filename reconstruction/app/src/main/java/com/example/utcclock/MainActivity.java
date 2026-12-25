package com.example.utcclock;

import android.app.Activity;
import android.Manifest;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import java.util.Calendar;
import java.util.TimeZone;

public final class MainActivity extends Activity {

    private TimePicker timePicker;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        timePicker = findViewById(R.id.timePicker);
        timePicker.setIs24HourView(true);
        status = findViewById(R.id.status);

        // Default the picker to one minute from now, in UTC.
        Calendar now = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        now.add(Calendar.MINUTE, 1);
        timePicker.setHour(now.get(Calendar.HOUR_OF_DAY));
        timePicker.setMinute(now.get(Calendar.MINUTE));

        Button set = findViewById(R.id.setAlarm);
        set.setOnClickListener(v -> setAlarm());

        Button cancel = findViewById(R.id.cancelAlarm);
        cancel.setOnClickListener(v -> {
            AlarmScheduler.cancel(this);
            refreshStatus();
        });

        Button pinWidget = findViewById(R.id.pinWidget);
        pinWidget.setOnClickListener(v -> pinClockWidget());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private void setAlarm() {
        int hour = timePicker.getHour();
        int minute = timePicker.getMinute();
        long trigger = NativeUtc.nextUtcAlarm(hour, minute, System.currentTimeMillis());

        if (AlarmScheduler.schedule(this, trigger)) {
            Toast.makeText(this,
                    getString(R.string.alarm_set, NativeUtc.formatUtc(trigger)),
                    Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, R.string.exact_alarm_required, Toast.LENGTH_LONG).show();
            AlarmScheduler.requestExactAlarmPermission(this);
        }
        refreshStatus();
    }

    private void refreshStatus() {
        if (!AlarmScheduler.canScheduleExactAlarms(this)) {
            status.setText(R.string.exact_alarm_required);
            return;
        }
        long alarm = AlarmScheduler.getSavedAlarm(this);
        if (alarm > System.currentTimeMillis()) {
            status.setText(getString(R.string.next_alarm, NativeUtc.formatUtc(alarm)));
        } else {
            status.setText(R.string.no_alarm);
        }
    }

    private void pinClockWidget() {
        AppWidgetManager manager = getSystemService(AppWidgetManager.class);
        ComponentName provider = new ComponentName(this, ClockWidgetProvider.class);
        if (manager != null && manager.isRequestPinAppWidgetSupported()) {
            manager.requestPinAppWidget(provider, null, null);
        } else {
            Toast.makeText(this, R.string.widget_pin_unsupported, Toast.LENGTH_LONG).show();
        }
    }
}
