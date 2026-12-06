package io.github.vastcoreos.dockbg

import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface
import io.github.lingqiqi5211.ezhooktool.xposed.EzXposed
import io.github.vastcoreos.dockbg.rules.DockGlassRendererSystemUI
import io.github.vastcoreos.dockbg.rules.HomeDockWindow
import io.github.vastcoreos.dockbg.rules.ShowDockIconTitle
import io.github.vastcoreos.dockbg.util.Log
import io.github.vastcoreos.dockbg.util.Prefs

/**
 * 独立模块入口：Dock 栏背景。
 *
 * OS4 上 Dock 背景由 WMS 自己绘制（桌面是 Flutter，没有 Java 入口），所以主体跑在
 * system_server；高级材质玻璃由 SystemUI 渲染；桌面侧只剩「显示应用标题」这类小 Hook。
 */
class DockBgModule : XposedModule() {

    private companion object {
        const val TAG = "DockBg"
        const val PKG_SYSTEMUI = "com.android.systemui"
        const val PKG_LAUNCHER = "com.miui.home"
    }

    @Volatile
    private var glassInstalled = false

    @Volatile
    private var launcherInstalled = false

    override fun onModuleLoaded(param: XposedModuleInterface.ModuleLoadedParam) {
        EzXposed.initOnModuleLoaded(this, param)
    }

    override fun onPackageLoaded(param: XposedModuleInterface.PackageLoadedParam) {
        val name = param.packageName
        if (name != PKG_SYSTEMUI && name != PKG_LAUNCHER) return
        EzXposed.initOnPackageLoaded(param)
    }

    override fun onPackageReady(param: XposedModuleInterface.PackageReadyParam) {
        when (param.packageName) {
            PKG_SYSTEMUI -> {
                if (glassInstalled) return
                glassInstalled = true
                EzXposed.initOnPackageReady(param)
                EzXposed.onTargetReady { installGlassRenderer() }
            }

            PKG_LAUNCHER -> {
                if (launcherInstalled) return
                launcherInstalled = true
                EzXposed.initOnPackageReady(param)
                EzXposed.onTargetReady { installLauncherHooks(param.classLoader) }
            }
        }
    }

    override fun onSystemServerStarting(param: XposedModuleInterface.SystemServerStartingParam) {
        EzXposed.initOnSystemServerStarting(param)
        EzXposed.onTargetReady { installSystemServer() }
    }

    private fun installSystemServer() {
        attachPrefs()
        if (!Prefs.getBoolean(Prefs.KEY_ENABLED, true)) {
            Log.i(TAG, "module disabled, skip system_server hooks")
            return
        }
        if (!Prefs.getBoolean(Prefs.KEY_BG_ENABLE, true)) {
            Log.i(TAG, "dock background is off, skip")
            return
        }
        runCatching { HomeDockWindow().init() }
            .onFailure { Log.e(TAG, "HomeDockWindow init failed: ${it.message}") }
    }

    private fun installGlassRenderer() {
        attachPrefs()
        if (!Prefs.getBoolean(Prefs.KEY_ENABLED, true)) return
        runCatching { DockGlassRendererSystemUI().init() }
            .onFailure { Log.e(TAG, "glass renderer init failed: ${it.message}") }
    }

    private fun installLauncherHooks(classLoader: ClassLoader) {
        attachPrefs()
        if (!Prefs.getBoolean(Prefs.KEY_ENABLED, true)) return
        if (Prefs.getBoolean(Prefs.KEY_ICON_TITLE, false)) {
            runCatching { ShowDockIconTitle.init(classLoader) }
                .onFailure { Log.e(TAG, "dock icon title hook failed: ${it.message}") }
        }
    }

    private fun attachPrefs() {
        runCatching { Prefs.attach(getRemotePreferences(Prefs.GROUP)) }
            .onFailure { Log.w(TAG, "remote preferences unavailable: ${it.message}") }
    }
}
