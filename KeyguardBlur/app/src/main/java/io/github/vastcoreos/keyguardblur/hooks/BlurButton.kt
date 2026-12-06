package io.github.vastcoreos.keyguardblur.hooks

import android.app.KeyguardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Outline
import android.graphics.drawable.LayerDrawable
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.ImageView
import io.github.lingqiqi5211.ezhooktool.core.findAllMethods
import io.github.lingqiqi5211.ezhooktool.core.loadClass
import io.github.lingqiqi5211.ezhooktool.xposed.common.HookParam
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.createHooks
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.getObjectFieldAs
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.getObjectFieldOrNullAs
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.setBooleanField
import io.github.vastcoreos.keyguardblur.util.Log
import io.github.vastcoreos.keyguardblur.util.Prefs
import io.github.vastcoreos.keyguardblur.util.addMiBackgroundBlendColor
import io.github.vastcoreos.keyguardblur.util.clearMiBackgroundBlendColor
import io.github.vastcoreos.keyguardblur.util.createBlurDrawable
import io.github.vastcoreos.keyguardblur.util.setMiBackgroundBlurMode
import io.github.vastcoreos.keyguardblur.util.setMiBackgroundBlurRadius
import io.github.vastcoreos.keyguardblur.util.setMiViewBlurMode
import io.github.vastcoreos.keyguardblur.util.setPassWindowBlurEnabled

/**
 * 锁屏底部两个按钮（左：负一屏/钱包等，右：相机）的背景模糊。
 *
 * 走的是 SystemUI 自己的 KeyguardBottomAreaInjector#updateLeftIcon / updateRightIcon，
 * 属于 HyperOS 2.0.200 之前的实现路径。
 */
object BlurButton {

    private const val TAG = "BlurButton"

    private val radius by lazy { Prefs.getInt(Prefs.KEY_RADIUS, Prefs.DEFAULT_RADIUS) }
    private val hyperBlur by lazy { Prefs.getBoolean(Prefs.KEY_HYPER_BLUR, false) }
    private val bgColor by lazy { Prefs.getInt(Prefs.KEY_BG_COLOR, Prefs.DEFAULT_BG_COLOR) }
    private val blurButton by lazy { isTransparencyLow(bgColor) }
    private val leftButtonType by lazy { Prefs.getStringAsInt(Prefs.KEY_LEFT_BUTTON_TYPE, 0) }

    // 原版这里读“锁屏隐藏相机”开关；独立模块里没有那个开关，默认保留右侧按钮
    private val removeRight = false

    fun init(classLoader: ClassLoader) {
        val injector = loadClass("com.android.keyguard.injector.KeyguardBottomAreaInjector", classLoader)
        injector.findAllMethods { filter { name in setOf("updateLeftIcon", "updateRightIcon") } }
            .createHooks {
                after { param ->
                    runCatching {
                        if (hyperBlur) hyperBlur(param) else systemBlur(param)
                        if (blurButton) param.thisObject.setBooleanField(
                            "mBottomIconRectIsDeep",
                            isColorDark(bgColor)
                        )
                    }.onFailure { Log.e(TAG, "update icon hook failed: ${it.message}") }
                }
            }
        Log.i(TAG, "KeyguardBottomAreaInjector hooks installed")
    }

    private fun systemBlur(param: HookParam) {
        val leftView: ImageView = param.thisObject.getObjectFieldOrNullAs<ImageView>("mLeftButton") ?: return
        val rightView: ImageView = param.thisObject.getObjectFieldOrNullAs<ImageView>("mRightButton") ?: return
        val context = param.thisObject.getObjectFieldAs("mContext") as? Context ?: return
        val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager ?: return

        if (keyguardManager.isKeyguardLocked) {
            leftView.background = if (leftButtonType != 1) setNewBackgroundBlur(leftView) else null
            rightView.background = if (!removeRight) setNewBackgroundBlur(rightView) else null
        } else {
            leftView.background = null
            rightView.background = null
        }
    }

    private fun hyperBlur(param: HookParam) {
        val leftView: ImageView? = param.thisObject.getObjectFieldOrNullAs("mLeftButton")
        val rightView: ImageView? = param.thisObject.getObjectFieldOrNullAs("mRightButton")
        if (leftView != null && leftButtonType != 1) addHyBlur(leftView)
        if (rightView != null && !removeRight) addHyBlur(rightView)
    }

    fun setNewBackgroundBlur(imageView: ImageView): LayerDrawable? {
        val blurDrawable = createBlurDrawable(
            imageView, 40, 100, Color.argb(60, 255, 255, 255)
        ) ?: return null
        val layoutDrawable = LayerDrawable(arrayOf(blurDrawable))
        layoutDrawable.setLayerInset(0, radius, radius, radius, radius)
        return layoutDrawable
    }

    fun addHyBlur(view: ImageView) {
        val hyRadius = mapValueToRange(radius)

        view.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setOval(
                    (view.width / 2) - hyRadius,
                    (view.height / 2) - hyRadius,
                    (view.width / 2) + hyRadius,
                    (view.height / 2) + hyRadius
                )
            }
        }

        view.clipToOutline = true
        view.clearMiBackgroundBlendColor()
        view.setPassWindowBlurEnabled(true)
        view.setMiViewBlurMode(1)
        view.setMiBackgroundBlurMode(1)
        view.setMiBackgroundBlurRadius(100)
        view.addMiBackgroundBlendColor(bgColor, 101)
    }

    private fun mapValueToRange(dynamicValue: Int): Int = 60 + ((dynamicValue - 10) * 60 / 50)

    fun isTransparencyLow(color: Int): Boolean = ((color shr 24) and 0xFF) > 92

    fun isColorDark(color: Int): Boolean {
        val red = (color shr 16) and 0xFF
        val green = (color shr 8) and 0xFF
        val blue = color and 0xFF
        val brightness = 0.299 * red + 0.587 * green + 0.114 * blue
        return brightness < 128
    }
}