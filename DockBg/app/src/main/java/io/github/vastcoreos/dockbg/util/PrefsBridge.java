/* SPDX-License-Identifier: AGPL-3.0-or-later */
package io.github.vastcoreos.dockbg.util;

/** Java 侧读配置的统一入口，等价于 HyperCeiler 的 PrefsBridge。 */
public final class PrefsBridge {
    private PrefsBridge() { }

    public static boolean getBoolean(String key, boolean def) {
        return Prefs.getBoolean(key, def);
    }

    public static int getInt(String key, int def) {
        return Prefs.getInt(key, def);
    }

    public static String getString(String key, String def) {
        return Prefs.getString(key, def);
    }

    public static int getStringAsInt(String key, int def) {
        return Prefs.getStringAsInt(key, def);
    }

    public static void putBoolean(String key, boolean value) {
        Prefs.putBoolean(key, value);
    }

    public static void putInt(String key, int value) {
        Prefs.putInt(key, value);
    }

    public static void putString(String key, String value) {
        Prefs.putString(key, value);
    }
}
