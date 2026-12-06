package io.github.vastcoreos.datadisplay.util

import android.os.Build

/**
 * 只保留功能代码真正需要的版本判断。
 *
 * 注意：本独立模块刻意不做“系统版本准入”限制，这里的判断仅用于功能内部的分支适配
 * （例如 HyperOS 3 与 4 的字段名/布局差异）。
 */
internal fun getProp(key: String, def: String = ""): String = runCatching {
    val clazz = Class.forName("android.os.SystemProperties")
    val get = clazz.getMethod("get", String::class.java, String::class.java)
    (get.invoke(null, key, def) as? String).orEmpty()
}.getOrDefault(def)

internal fun getPropInt(key: String, def: Int = 0): Int =
    getProp(key).toIntOrNull() ?: def

val androidSdk: Int get() = Build.VERSION.SDK_INT

val hyperOsSdk: Float by lazy { getProp("ro.mi.os.version.code").toFloatOrNull() ?: 0f }

fun isMoreAndroidVersion(code: Int): Boolean = androidSdk >= code

fun isHyperOSVersion(code: Float): Boolean = hyperOsSdk == code

fun isMoreHyperOSVersion(code: Float): Boolean = hyperOsSdk >= code