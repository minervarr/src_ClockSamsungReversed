#include <jni.h>

#include <cstdio>
#include <ctime>

namespace {

// Formats epoch millis as "HH:mm UTC". UTC has no DST, so gmtime_r/timegm
// are exact and the result does not depend on the device time zone.
void format_utc(jlong millis, char *out, size_t out_size) {
    time_t seconds = static_cast<time_t>(millis / 1000);
    struct tm utc{};
    gmtime_r(&seconds, &utc);
    strftime(out, out_size, "%H:%M UTC", &utc);
}

}  // namespace

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_utcclock_NativeUtc_formatUtc(JNIEnv *env, jclass, jlong millis) {
    char buffer[32];
    format_utc(millis, buffer, sizeof(buffer));
    return env->NewStringUTF(buffer);
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_example_utcclock_NativeUtc_nextUtcAlarm(
        JNIEnv *, jclass, jint hour, jint minute, jlong now_millis) {
    time_t now = static_cast<time_t>(now_millis / 1000);
    struct tm now_utc{};
    gmtime_r(&now, &now_utc);

    struct tm alarm = now_utc;
    alarm.tm_hour = hour;
    alarm.tm_min = minute;
    alarm.tm_sec = 0;

    time_t alarm_seconds = timegm(&alarm);
    if (alarm_seconds <= now) {
        // timegm() normalizes tm_mday overflow (month/year rollover).
        alarm.tm_mday += 1;
        alarm_seconds = timegm(&alarm);
    }

    return static_cast<jlong>(alarm_seconds) * 1000;
}
