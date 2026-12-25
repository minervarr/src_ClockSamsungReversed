package com.example.utcclock;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

/**
 * Portable live clock: a home-screen widget. The TextClock in the widget
 * layout handles its own per-minute updates; updatePeriodMillis is 0.
 */
public final class ClockWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            RemoteViews views = new RemoteViews(
                    context.getPackageName(), R.layout.widget_clock);

            PendingIntent open = PendingIntent.getActivity(
                    context,
                    0,
                    new Intent(context, MainActivity.class),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            views.setOnClickPendingIntent(R.id.widget_root, open);
            appWidgetManager.updateAppWidget(appWidgetId, views);
        }
    }
}
