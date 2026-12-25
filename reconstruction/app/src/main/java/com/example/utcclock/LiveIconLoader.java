package com.example.utcclock;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Samsung One UI Home "live icon" entry point.
 *
 * <p>The manifest flag {@code LiveIconSupport=true} tells the launcher that
 * this app can supply a Drawable on demand. The launcher is expected to load
 * this class and call {@link #getLiveIcon(Context)}; the app does not run a
 * timer or service for it. AOSP launchers ignore this contract; use the
 * home-screen widget as the portable fallback.</p>
 *
 * <p>Newer One UI builds use the three-argument overload. Both are provided so
 * either signature can be found.</p>
 */
public final class LiveIconLoader {

    private LiveIconLoader() {
    }

    public static Drawable getLiveIcon(Context context) {
        return render(context);
    }

    @SuppressWarnings("unused")
    public static Drawable getLiveIcon(Context context, int flag, Resources themeRes) {
        return render(context);
    }

    private static Drawable render(Context context) {
        Resources res = context.getResources();

        int size;
        try {
            size = res.getDimensionPixelSize(android.R.dimen.app_icon_size);
        } catch (Resources.NotFoundException e) {
            size = 0;
        }
        size = Math.max(size, 192);

        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        Paint background = new Paint(Paint.ANTI_ALIAS_FLAG);
        background.setColor(0xFF0B1220);
        float radius = size * 0.22f;
        canvas.drawRoundRect(new RectF(0, 0, size, size), radius, radius, background);

        SimpleDateFormat format = new SimpleDateFormat("HH:mm", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        String time = format.format(new Date());

        Paint timePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        timePaint.setColor(Color.WHITE);
        timePaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        timePaint.setTextAlign(Paint.Align.CENTER);
        timePaint.setTextSize(size * 0.29f);

        Paint.FontMetrics metrics = timePaint.getFontMetrics();
        float timeCenterY = size * 0.49f;
        float timeBaseline = timeCenterY - (metrics.ascent + metrics.descent) / 2f;
        canvas.drawText(time, size / 2f, timeBaseline, timePaint);

        Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(0xFF60A5FA);
        labelPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(size * 0.11f);
        canvas.drawText("UTC", size / 2f, size * 0.80f, labelPaint);

        bitmap.setDensity(res.getDisplayMetrics().densityDpi);
        return new BitmapDrawable(res, bitmap);
    }
}
