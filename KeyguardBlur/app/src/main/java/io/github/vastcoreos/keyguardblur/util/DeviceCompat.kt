package io.github.vastcoreos.keyguardblur.util

import android.os.Build

/**
 * 版本判断。本模块不做“系统版本准入”，这里的判断只用来决定锁屏按钮由哪条路径负责
 * （HyperOS 2.0.200 起锁屏快捷按钮搬进了 AOD 插件）。
 */
internal fun getProp(key: String, def: String = ""): String = runCatching {
    val clazz = Class.forName("android.os.SystemProperties")
    val get = clazz.getMethod("get", String::class.java, String::class.java)
    (get.invoke(null, key, def) as? String).orEmpty()
}.getOrDefault(def)

val androidSdk: Int get() = Build.VERSION.SDK_INT

val hyperOsSdk: Float by lazy { getProp("ro.mi.os.version.code").toFloatOrNull() ?: 0f }

private val systemVersionIncremental: String by lazy {
    getProp("ro.mi.os.version.incremental").ifEmpty { getProp("ro.system.build.version.incremental") }
}

/** 系统版本号的第三段，例如 2.0.200 里的 200 */
private val smallVersion: Int by lazy {
    val parts = systemVersionIncremental.split(".")
    if (parts.size >= 3) parts[2].toIntOrNull() ?: 0 else 0
}

fun isMoreAndroidVersion(code: Int): Boolean = androidSdk >= code

fun isMoreHyperOSVersion(code: Float): Boolean = hyperOsSdk >= code

fun isMoreSmallVersion(code: Int, osVersion: Float): Boolean =
    if (hyperOsSdk == osVersion) smallVersion >= code else hyperOsSdk > osVersion