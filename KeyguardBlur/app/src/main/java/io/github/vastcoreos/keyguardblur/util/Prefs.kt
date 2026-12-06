package io.github.vastcoreos.keyguardblur.util

import android.content.Context
import android.content.SharedPreferences

/**
 * 配置读写。SystemUI 进程通过 LSPosed 的 getRemotePreferences("config") 读取本模块的 config.xml。
 */
object Prefs {

    const val GROUP = "config"

    const val KEY_ENABLED = "enabled"
    const val KEY_BLUR = "system_ui_lock_screen_blur_button"
    const val KEY_HYPER_BLUR = "system_ui_lock_screen_hyper_blur_button"
    const val KEY_BG_COLOR = "system_ui_lock_screen_blur_button_bg_color"
    const val KEY_RADIUS = "system_ui_lock_screen_blur_button_radius"
    const val KEY_LEFT_BUTTON_TYPE = "system_ui_lock_screen_bottom_left_button"

    const val DEFAULT_RADIUS = 40
    const val DEFAULT_BG_COLOR = 0

    @Volatile
    private var prefs: SharedPreferences? = null

    fun attach(sp: SharedPreferences?) {
        prefs = sp
    }

    fun attach(context: Context) {
        prefs = context.getSharedPreferences(GROUP, Context.MODE_PRIVATE)
    }

    fun getBoolean(key: String, def: Boolean): Boolean =
        runCatching { prefs?.getBoolean(key, def) ?: def }.getOrDefault(def)

    fun getInt(key: String, def: Int): Int =
        runCatching { prefs?.getInt(key, def) ?: def }.getOrDefault(def)

    fun getString(key: String, def: String): String =
        runCatching { prefs?.getString(key, def) ?: def }.getOrDefault(def)

    fun getStringAsInt(key: String, def: Int): Int =
        runCatching { prefs?.getString(key, null)?.toIntOrNull() ?: def }.getOrDefault(def)
}