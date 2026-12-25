package com.example.utcclock;

/**
 * Tiny JNI bridge. All time arithmetic here is UTC-only.
 */
public final class NativeUtc {

    static {
        System.loadLibrary("utcclock");
    }

    private NativeUtc() {
    }

    /** Formats an epoch-millis instant as "HH:mm UTC". */
    public static native String formatUtc(long epochMillis);

    /**
     * Returns the next epoch-millis instant at {@code hour:minute} UTC,
     * today if it is still in the future, otherwise tomorrow.
     */
    public static native long nextUtcAlarm(int hour, int minute, long nowMillis);
}
