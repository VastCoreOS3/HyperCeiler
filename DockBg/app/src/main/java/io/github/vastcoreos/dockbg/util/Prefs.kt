package io.github.vastcoreos.dockbg.util

import android.content.Context
import android.content.SharedPreferences

/**
 * 配置读写。system_server / SystemUI / 桌面进程都通过 getRemotePreferences("config") 拿同一份
 * config.xml，因此参数一改，三个进程看到的是同一套值。
 */
object Prefs {

    const val GROUP = "config"

    const val KEY_ENABLED = "enabled"
    const val KEY_BG_ENABLE = "home_dock_bg_custom_enable"
    const val KEY_BG_STYLE = "home_dock_add_blur"
    const val KEY_BG_COLOR = "home_dock_bg_color"
    const val KEY_HEIGHT = "home_dock_bg_height"
    const val KEY_MARGIN_H = "home_dock_bg_margin_horizontal"
    const val KEY_MARGIN_B = "home_dock_bg_margin_bottom"
    const val KEY_RADIUS = "home_dock_bg_radius"
    const val KEY_UNLOCK_STYLE = "home_dock_unlock_style"
    const val KEY_ICON_TITLE = "home_dock_icon_title"
    const val KEY_ALL_APP = "home_dock_bg_all_app"
    const val KEY_HOME_MODE = "home_other_home_mode"

    const val DEFAULT_HEIGHT = 150
    const val DEFAULT_MARGIN_H = 25
    const val DEFAULT_MARGIN_B = 15
    const val DEFAULT_RADIUS = 30
    const val DEFAULT_STYLE = 1
    const val DEFAULT_UNLOCK_STYLE = "daybreak"

    @Volatile
    private var prefs: SharedPreferences? = null

    /** 与 HyperCeiler 的 hook cache 等价：进程内覆盖层，优先级高于远端快照 */
    private val hookCache = java.util.concurrent.ConcurrentHashMap<String, Any>()

    @JvmStatic
    fun putHookCache(key: String, value: Any) {
        hookCache[key] = value
    }

    @JvmStatic
    fun removeHookCache(key: String) {
        hookCache.remove(key)
    }

    @JvmStatic
    fun attach(sp: SharedPreferences?) {
        prefs = sp
    }

    @JvmStatic
    fun attach(context: Context) {
        prefs = context.getSharedPreferences(GROUP, Context.MODE_PRIVATE)
    }

    @JvmStatic
    fun getSharedPreferences(): SharedPreferences? = prefs

    @JvmStatic
    fun getBoolean(key: String, def: Boolean = false): Boolean {
        (hookCache[key] as? Boolean)?.let { return it }
        return runCatching { prefs?.getBoolean(key, def) ?: def }.getOrDefault(def)
    }

    @JvmStatic
    fun getInt(key: String, def: Int): Int {
        (hookCache[key] as? Int)?.let { return it }
        return runCatching { prefs?.getInt(key, def) ?: def }.getOrDefault(def)
    }

    @JvmStatic
    fun getString(key: String, def: String): String {
        (hookCache[key] as? String)?.let { return it }
        return runCatching { prefs?.getString(key, def) ?: def }.getOrDefault(def)
    }

    @JvmStatic
    fun getStringAsInt(key: String, def: Int): Int {
        (hookCache[key] as? String)?.toIntOrNull()?.let { return it }
        return runCatching { prefs?.getString(key, null)?.toIntOrNull() ?: def }.getOrDefault(def)
    }

    @JvmStatic
    fun putBoolean(key: String, value: Boolean) {
        runCatching { prefs?.edit()?.putBoolean(key, value)?.apply() }
    }

    @JvmStatic
    fun putInt(key: String, value: Int) {
        runCatching { prefs?.edit()?.putInt(key, value)?.apply() }
    }

    @JvmStatic
    fun putString(key: String, value: String) {
        runCatching { prefs?.edit()?.putString(key, value)?.apply() }
    }

    @JvmStatic
    fun remove(key: String) {
        runCatching { prefs?.edit()?.remove(key)?.apply() }
    }
}
