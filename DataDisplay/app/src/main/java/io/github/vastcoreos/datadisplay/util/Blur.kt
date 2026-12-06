package io.github.vastcoreos.datadisplay.util

import android.view.View

/**
 * 调用 MIUI/HyperOS View 私有的 chooseBackgroundBlurContainer(View) 方法，
 * 用于让控件跟随系统背景模糊容器（缺失时静默失败，不影响功能）。
 */

private val chooseBackgroundBlurContainerMethod by lazy {
    runCatching {
        View::class.java.getDeclaredMethod(
            "chooseBackgroundBlurContainer",
            View::class.java
        ).apply { isAccessible = true }
    }.getOrNull()
}

fun View.chooseBackgroundBlurContainer(container: View?) {
    runCatching { chooseBackgroundBlurContainerMethod?.invoke(this, container) }
}