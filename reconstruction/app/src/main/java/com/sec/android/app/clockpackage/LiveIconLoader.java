package com.sec.android.app.clockpackage;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.Log;

/**
 * Compatibility shim for One UI Home's clock live-icon path.
 *
 * <p>One UI Home's LiveIconSupplier is hardcoded to the
 * {@code com.sec.android.app.clockpackage} package. When the app is built with
 * that applicationId, the framework may look for this class in that package.
 * It delegates to the actual implementation.</p>
 */
public final class LiveIconLoader {

    private LiveIconLoader() {
    }

    public static Drawable getLiveIcon(Context context) {
        Log.d("LiveIconLoader", "clockpackage shim: getLiveIcon(Context)");
        return com.example.utcclock.LiveIconLoader.getLiveIcon(context);
    }

    public static Drawable getLiveIcon(Context context, int flag, Resources themeRes) {
        Log.d("LiveIconLoader", "clockpackage shim: getLiveIcon(Context,int,Resources)");
        return com.example.utcclock.LiveIconLoader.getLiveIcon(context, flag, themeRes);
    }
}
