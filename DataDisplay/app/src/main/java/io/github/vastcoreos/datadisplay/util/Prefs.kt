package io.github.vastcoreos.datadisplay.util

import android.content.Context
import android.content.SharedPreferences

/**
 * 配置读写。
 *
 * 运行在 SystemUI 进程时，通过 LSPosed 的 getRemotePreferences("config") 读取模块自己
 * 的 SharedPreferences（同名文件 config.xml），因此设置页写入的值能被目标进程读到。
 */
object Prefs {

    const val GROUP = "config"

    const val KEY_ENABLED = "enabled"
    const val KEY_BRIGHTNESS = "system_ui_control_center_qs_brightness_top_value_show"
    const val KEY_VOLUME = "system_ui_control_center_qs_volume_top_value_show"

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

    fun getString(key: String, def: String): String =
        runCatching { prefs?.getString(key, def) ?: def }.getOrDefault(def)

    fun getStringAsInt(key: String, def: Int): Int =
        runCatching { prefs?.getString(key, null)?.toIntOrNull() ?: def }.getOrDefault(def)

    fun getInt(key: String, def: Int): Int =
        runCatching { prefs?.getInt(key, def) ?: def }.getOrDefault(def)
}