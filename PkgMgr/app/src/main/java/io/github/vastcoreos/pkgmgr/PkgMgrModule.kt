package io.github.vastcoreos.pkgmgr

import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface
import io.github.lingqiqi5211.ezhooktool.xposed.EzXposed
import io.github.vastcoreos.pkgmgr.rules.PackageHooks

/**
 * 独立模块入口：包管理服务（PackageManagerService）。
 *
 * 只跑 system_server 一个进程，安装窗口一过就没事干，启动开销可以忽略。
 * 五个开关在系统启动时读取一次，改完必须重启。
 */
class PkgMgrModule : XposedModule() {

    private companion object {
        const val TAG = "Module"
    }

    override fun onModuleLoaded(param: XposedModuleInterface.ModuleLoadedParam) {
        EzXposed.initOnModuleLoaded(this, param)
        Prefs.attach(getRemotePreferences(Prefs.GROUP))
        Log.i(TAG, "loaded")
    }

    override fun onSystemServerStarting(param: XposedModuleInterface.SystemServerStartingParam) {
        EzXposed.initOnSystemServerStarting(param)
        EzXposed.onTargetReady {
            runCatching { PackageHooks.install(param.classLoader) }
                .onFailure { Log.e(TAG, "install failed", it) }
        }
    }
}