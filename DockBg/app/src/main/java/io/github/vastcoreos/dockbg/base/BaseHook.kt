package io.github.vastcoreos.dockbg.base

import android.net.Uri
import io.github.libxposed.api.XposedInterface
import io.github.lingqiqi5211.ezhooktool.xposed.java.Deoptimizers
import io.github.lingqiqi5211.ezhooktool.xposed.java.Hooks
import java.util.concurrent.CopyOnWriteArrayList

/**
 * 极简版 HyperCeiler BaseHook：只保留移植过来的规则代码真正用到的部分。
 * 原版里 init/onChange 生命周期由 HyperCeiler 的模块入口驱动，这里由我们自己的入口调用。
 */
open class BaseHook {

    val TAG: String = javaClass.simpleName

    private val cleanups = CopyOnWriteArrayList<Runnable>()

    open fun init() {}

    open fun onChange(selfChange: Boolean, changed: Uri?) {}

    open fun useDexKit(): Boolean = false

    open fun initDexKit(): Boolean = true

    /** 进程退出/热重载时统一回收，避免动画线程和 Surface 泄漏 */
    fun registerHotReloadCleanup(cleanup: Runnable) {
        cleanups.add(cleanup)
    }

    fun runCleanups() {
        cleanups.forEach { runCatching { it.run() } }
        cleanups.clear()
    }

    companion object {
        private val runtimeState = java.util.concurrent.ConcurrentHashMap<String, Any>()

        @JvmStatic
        fun putHotReloadRuntimeState(key: String, value: Any) {
            runtimeState[key] = value
        }

        @Suppress("UNCHECKED_CAST")
        @JvmStatic
        fun <T> getHotReloadRuntimeState(key: String, type: Class<T>): T? =
            runtimeState[key]?.takeIf { type.isInstance(it) } as? T

        /** 直接接管原方法（走 libxposed 的 Hooker 链，保留原始参数语义）。 */
        @JvmStatic
        fun chain(method: java.lang.reflect.Method, hooker: XposedInterface.Hooker): XposedInterface.HookHandle =
            Hooks.intercept(method, hooker)

        /** 让 ART 丢掉对某个方法的 AOT 内联，否则 hook 可能不生效。 */
        @JvmStatic
        fun deoptimize(method: java.lang.reflect.Method): Boolean =
            runCatching { Deoptimizers.deoptimize(method) }.getOrDefault(false)
    }
}
