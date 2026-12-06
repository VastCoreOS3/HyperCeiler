package io.github.vastcoreos.dockbg.util;

import android.content.Context;

/** 拿一个能查询 ContentProvider 的 Context（system_server 里没有 Application）。 */
public final class ContextUtils {

    public static final int FlAG_ONLY_ANDROID = 1;

    private ContextUtils() {}

    public static Context getContextNoError(int flags) {
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Object thread = activityThread.getDeclaredMethod("currentActivityThread").invoke(null);
            if (thread == null) return null;
            if ((flags & FlAG_ONLY_ANDROID) == 0) {
                Object application = activityThread.getDeclaredMethod("getApplication").invoke(thread);
                if (application instanceof Context) return (Context) application;
            }
            Object system = activityThread.getDeclaredMethod("getSystemContext").invoke(thread);
            if (system instanceof Context) return (Context) system;
        } catch (Throwable ignored) {
            // 拿不到就当没有 Context，调用方本身都能降级
        }
        return null;
    }
}
