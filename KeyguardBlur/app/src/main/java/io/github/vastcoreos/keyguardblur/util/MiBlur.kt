package io.github.vastcoreos.keyguardblur.util

import android.view.View

/**
 * MIUI / HyperOS View 的私有模糊方法。非 MIUI 设备上这些方法不存在，
 * 所以每次调用都包一层 runCatching，失效时静默跳过。
 */

private val setMiViewBlurMode by lazy { find("setMiViewBlurMode", Integer.TYPE) }
private val setMiBackgroundBlurMode by lazy { find("setMiBackgroundBlurMode", Integer.TYPE) }
private val setPassWindowBlurEnabled by lazy { find("setPassWindowBlurEnabled", java.lang.Boolean.TYPE) }
private val setMiBackgroundBlurRadius by lazy { find("setMiBackgroundBlurRadius", Integer.TYPE) }
private val addMiBackgroundBlendColor by lazy { find("addMiBackgroundBlendColor", Integer.TYPE, Integer.TYPE) }
private val clearMiBackgroundBlendColor by lazy { find("clearMiBackgroundBlendColor") }

private fun find(name: String, vararg types: Class<*>): java.lang.reflect.Method? = runCatching {
    View::class.java.getDeclaredMethod(name, *types).apply { isAccessible = true }
}.getOrNull()

fun View.setMiViewBlurMode(mode: Int) {
    runCatching { setMiViewBlurMode?.invoke(this, mode) }
}

fun View.setMiBackgroundBlurMode(mode: Int) {
    runCatching { setMiBackgroundBlurMode?.invoke(this, mode) }
}

fun View.setMiBackgroundBlurRadius(radius: Int) {
    runCatching { setMiBackgroundBlurRadius?.invoke(this, radius) }
}

fun View.setPassWindowBlurEnabled(enabled: Boolean) {
    runCatching { setPassWindowBlurEnabled?.invoke(this, enabled) }
}

fun View.addMiBackgroundBlendColor(color: Int, blendMode: Int) {
    runCatching { addMiBackgroundBlendColor?.invoke(this, color, blendMode) }
}

fun View.clearMiBackgroundBlendColor() {
    runCatching { clearMiBackgroundBlendColor?.invoke(this) }
}