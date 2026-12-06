/*
 * 显示 Dock 栏应用标题：把桌面的 isHotseatsAppTitleHided() 固定返回 false。
 * 原版通过 HomeBaseHookNew 做版本分流，这里直接对两个候选类名各自尝试一次。
 */
package io.github.vastcoreos.dockbg.rules

import io.github.lingqiqi5211.ezhooktool.core.findMethod
import io.github.lingqiqi5211.ezhooktool.core.loadClass
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.createBeforeHook
import io.github.vastcoreos.dockbg.util.Log

object ShowDockIconTitle {

    private const val TAG = "ShowDockIconTitle"

    private val candidates = listOf(
        "com.miui.home.launcher.DeviceConfig",
        "com.miui.home.common.device.DeviceConfigs"
    )

    fun init(classLoader: ClassLoader) {
        candidates.forEach { name ->
            runCatching {
                loadClass(name, classLoader)
                    .findMethod { name("isHotseatsAppTitleHided") }
                    .createBeforeHook { it.result = false }
                Log.i(TAG, "hooked $name")
            }.onFailure { Log.w(TAG, "skip $name: ${it.message}") }
        }
    }
}
