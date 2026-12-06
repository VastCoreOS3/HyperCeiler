package io.github.vastcoreos.dockbg.util

import android.view.View

/**
 * 移植代码只用到这几个 MIUI 私有模糊方法；统一加空值/失败保护。
 */
object MiBlurUtilsKt {

    private val setMiViewBlurMode by lazy { find("setMiViewBlurMode", Integer.TYPE) }
    private val setMiBackgroundBlurRadius by lazy { find("setMiBackgroundBlurRadius", Integer.TYPE) }
    private val setPassWindowBlurEnabled by lazy { find("setPassWindowBlurEnabled", java.lang.Boolean.TYPE) }

    private fun find(name: String, vararg types: Class<*>): java.lang.reflect.Method? = runCatching {
        View::class.java.getDeclaredMethod(name, *types).apply { isAccessible = true }
    }.getOrNull()

    fun View.setMiViewBlurMode(mode: Int) {
        runCatching { setMiViewBlurMode?.invoke(this, mode) }
    }

    fun View.setMiBackgroundBlurRadius(radius: Int) {
        runCatching { setMiBackgroundBlurRadius?.invoke(this, radius) }
    }

    fun View.setPassWindowBlurEnabled(enabled: Boolean) {
        runCatching { setPassWindowBlurEnabled?.invoke(this, enabled) }
    }
}
