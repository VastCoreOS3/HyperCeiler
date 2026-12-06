package io.github.vastcoreos.dockbg.util

import android.os.Build

/** 版本与设备形态判断，只保留移植代码用到的项。 */
object DeviceCompat {

    internal fun getProp(key: String, def: String = ""): String = runCatching {
        val clazz = Class.forName("android.os.SystemProperties")
        val get = clazz.getMethod("get", String::class.java, String::class.java)
        (get.invoke(null, key, def) as? String).orEmpty()
    }.getOrDefault(def)

    val androidSdk: Int get() = Build.VERSION.SDK_INT

    val hyperOsSdk: Float by lazy { getProp("ro.mi.os.version.code").toFloatOrNull() ?: 0f }

    @JvmStatic
    fun isMoreAndroidVersion(code: Int): Boolean = androidSdk >= code

    @JvmStatic
    fun isMoreHyperOSVersion(code: Float): Boolean = hyperOsSdk >= code

    @JvmStatic
    fun isPad(): Boolean = runCatching {
        Class.forName("miui.os.Build").getField("IS_TABLET").getBoolean(null)
    }.getOrDefault(getProp("ro.build.characteristics").contains("tablet"))
}
