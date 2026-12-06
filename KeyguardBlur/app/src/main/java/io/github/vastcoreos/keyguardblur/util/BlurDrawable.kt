package io.github.vastcoreos.keyguardblur.util

import android.graphics.drawable.Drawable
import android.view.View

/**
 * 用 ViewRootImpl#createBackgroundBlurDrawable 造一个真正的背景模糊 Drawable。
 * 这是 HyperCeiler 里 BlurUtils.java 那段逻辑的 Kotlin 版。
 */
fun createBlurDrawable(view: View, blurRadius: Int, cornerRadius: Int, color: Int): Drawable? =
    runCatching {
        val viewRootImpl = view.callMethodAny("getViewRootImpl") ?: return null
        val drawable = viewRootImpl.callMethodAny("createBackgroundBlurDrawable") as? Drawable
            ?: return null
        drawable.callMethodAny("setBlurRadius", blurRadius)
        drawable.callMethodAny("setCornerRadius", cornerRadius)
        if (color != -1) drawable.callMethodAny("setColor", color)
        drawable
    }.onFailure {
        Log.e("BlurDrawable", "create blur drawable failed: ${it.message}")
    }.getOrNull()

/**
 * 按方法名 + 参数个数在类层级里找方法并调用，用来对付混淆/继承过来的私有方法。
 */
internal fun Any.callMethodAny(name: String, vararg args: Any?): Any? {
    var clazz: Class<*>? = this.javaClass
    while (clazz != null) {
        val method = clazz.declaredMethods.firstOrNull {
            it.name == name && it.parameterCount == args.size
        }
        if (method != null) {
            method.isAccessible = true
            return method.invoke(this, *args)
        }
        clazz = clazz.superclass
    }
    throw NoSuchMethodException("$name with ${args.size} args")
}