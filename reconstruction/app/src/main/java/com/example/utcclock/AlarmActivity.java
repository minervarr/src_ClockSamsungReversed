package com.example.utcclock;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.window.OnBackInvokedDispatcher;
import android.widget.Button;
import android.widget.TextView;

/**
 * Full-screen alarm screen. It is opened by the full-screen notification that
 * {@link AlarmService} posts at the alarm time.
 */
public final class AlarmActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alarm);

        // API 27+; API 26 uses the window flags below.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                            | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setVolumeControlStream(android.media.AudioManager.STREAM_ALARM);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::dismiss);
        }

        TextView now = findViewById(R.id.alarmNow);
        now.setText(NativeUtc.formatUtc(System.currentTimeMillis()));

        Button dismiss = findViewById(R.id.dismiss);
        dismiss.setOnClickListener(v -> dismiss());
    }

    @Override
    @SuppressLint("GestureBackNavigation")
    public void onBackPressed() {
        dismiss();
    }

    private void dismiss() {
        stopService(new Intent(this, AlarmService.class));
        AlarmScheduler.clearSaved(this);
        finishAndRemoveTask();
    }
}
