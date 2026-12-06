package io.github.vastcoreos.datadisplay

import android.content.ComponentName
import android.content.ContextWrapper
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface
import io.github.lingqiqi5211.ezhooktool.core.findMethod
import io.github.lingqiqi5211.ezhooktool.core.loadClass
import io.github.lingqiqi5211.ezhooktool.xposed.EzXposed
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.createAfterHook
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.getObjectFieldOrNull
import io.github.vastcoreos.datadisplay.hooks.DataDisplayHooks
import io.github.vastcoreos.datadisplay.util.Log
import io.github.vastcoreos.datadisplay.util.Prefs

/**
 * 独立模块入口。
 *
 * 目标进程：com.android.systemui
 * 做法：Hook 插件加载器 PluginInstance$PluginFactory#createPluginContext，
 *      当加载到控制中心插件 MiuiControlCenter 时，用该插件的 ClassLoader
 *      去安装“亮度/音量数值内联显示”的 Hook。
 */
class DataDisplayModule : XposedModule() {

    private companion object {
        const val TAG = "DataDisplay"
        const val TARGET_PACKAGE = "com.android.systemui"
    }

    private val controlCenter = ComponentName(
        "miui.systemui.plugin",
        "miui.systemui.controlcenter.MiuiControlCenter"
    )

    @Volatile
    private var targetClassLoader: ClassLoader? = null

    @Volatile
    private var installed = false

    override fun onModuleLoaded(param: XposedModuleInterface.ModuleLoadedParam) {
        EzXposed.initOnModuleLoaded(this, param)
    }

    override fun onPackageLoaded(param: XposedModuleInterface.PackageLoadedParam) {
        if (param.packageName != TARGET_PACKAGE) return
        EzXposed.initOnPackageLoaded(param)
    }

    override fun onPackageReady(param: XposedModuleInterface.PackageReadyParam) {
        if (param.packageName != TARGET_PACKAGE) return
        targetClassLoader = param.classLoader
        EzXposed.initOnPackageReady(param)
        EzXposed.onTargetReady { installHooks() }
    }

    private fun installHooks() {
        if (installed) return
        installed = true

        attachPrefs()

        if (!Prefs.getBoolean(Prefs.KEY_ENABLED, true)) {
            Log.i(TAG, "module disabled by user, skip")
            return
        }

        val loader = targetClassLoader
        if (loader == null) {
            Log.e(TAG, "target classloader is null, skip")
            return
        }

        runCatching {
            loadClass("com.android.systemui.shared.plugins.PluginInstance\$PluginFactory", loader)
                .findMethod { name("createPluginContext") }
                .createAfterHook { hook ->
                    runCatching {
                        val wrapper = hook.result as? ContextWrapper ?: return@runCatching
                        val componentName = hook.thisObject.getObjectFieldOrNull("componentName")
                            ?: hook.thisObject.getObjectFieldOrNull("mComponentName")
                        // componentName：HyperOS 4 字段名；mComponentName：HyperOS 3 及以前
                        if (componentName == controlCenter) {
                            Log.i(TAG, "control center plugin loaded, install value hooks")
                            DataDisplayHooks.initVolumeOrQSBrightnessValue(wrapper.classLoader)
                        }
                    }.onFailure { Log.e(TAG, "plugin hook callback failed: ${it.message}") }
                }
            Log.i(TAG, "PluginFactory hook installed")
        }.onFailure {
            Log.e(TAG, "install PluginFactory hook failed: ${it.message}")
        }
    }

    /**
     * 读取模块自己的 SharedPreferences（文件 config.xml）。
     * 拿不到时不影响功能，走默认值（启用 / 亮度 / 音量均开启）。
     */
    private fun attachPrefs() {
        runCatching { Prefs.attach(getRemotePreferences(Prefs.GROUP)) }
            .onFailure { Log.w(TAG, "remote preferences unavailable: ${it.message}") }
    }
}