package io.github.vastcoreos.keyguardblur.hooks

import android.graphics.drawable.Drawable
import android.widget.ImageView
import io.github.lingqiqi5211.ezhooktool.core.findMethod
import io.github.lingqiqi5211.ezhooktool.core.loadClass
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.createAfterHook
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.getObjectFieldAs
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.getObjectFieldOrNullAs
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.setBooleanField
import io.github.vastcoreos.keyguardblur.util.Log
import io.github.vastcoreos.keyguardblur.util.Prefs

/**
 * HyperOS 2.0.200 起，锁屏快捷按钮搬到了 AOD 插件里（com.miui.aod 的 ShortcutPluginImpl），
 * 所以要去钩 ShortcutViewLayoutController#updateShortcutView。
 * 这里的 classLoader 是 AOD 插件的 PluginClassLoader。
 */
object AodBlurButton {

    private const val TAG = "AodBlurButton"

    private val hyperBlur by lazy { Prefs.getBoolean(Prefs.KEY_HYPER_BLUR, false) }
    private val bgColor by lazy { Prefs.getInt(Prefs.KEY_BG_COLOR, Prefs.DEFAULT_BG_COLOR) }
    private val blurButton by lazy { BlurButton.isTransparencyLow(bgColor) }

    fun initLoader(classLoader: ClassLoader) {
        val controller = loadClass(
            "com.miui.keyguard.shortcuts.controller.ShortcutViewLayoutController",
            classLoader
        )

        controller.findMethod { name("updateShortcutView") }
            .createAfterHook { hook ->
                runCatching {
                    val entity = hook.args.firstOrNull() ?: return@runCatching
                    val drawable = entity.getObjectFieldOrNullAs<Drawable>("drawable")

                    val leftView: ImageView = hook.thisObject.getObjectFieldAs("shortcutViewLeft")
                    val rightView: ImageView = hook.thisObject.getObjectFieldAs("shortcutViewRight")

                    if (blurButton) {
                        hook.thisObject.setBooleanField(
                            "isBottomIconRectIsDeep",
                            BlurButton.isColorDark(bgColor)
                        )
                    }

                    if (hyperBlur) {
                        BlurButton.addHyBlur(leftView)
                        BlurButton.addHyBlur(rightView)
                    } else if (drawable != null) {
                        leftView.background = BlurButton.setNewBackgroundBlur(leftView)
                        rightView.background = BlurButton.setNewBackgroundBlur(rightView)
                    } else {
                        leftView.background = null
                        rightView.background = null
                    }
                }.onFailure { Log.e(TAG, "updateShortcutView hook failed: ${it.message}") }
            }

        Log.i(TAG, "ShortcutViewLayoutController hook installed")
    }
}