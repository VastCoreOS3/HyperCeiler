package io.github.vastcoreos.dockbg.base

import android.net.Uri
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
}
