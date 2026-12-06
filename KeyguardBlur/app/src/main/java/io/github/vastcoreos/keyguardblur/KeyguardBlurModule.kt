package io.github.vastcoreos.keyguardblur

import android.content.ComponentName
import android.content.ContextWrapper
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface
import io.github.lingqiqi5211.ezhooktool.core.findMethod
import io.github.lingqiqi5211.ezhooktool.core.loadClass
import io.github.lingqiqi5211.ezhooktool.xposed.EzXposed
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.createAfterHook
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.getObjectFieldOrNull
import io.github.vastcoreos.keyguardblur.hooks.AodBlurButton
import io.github.vastcoreos.keyguardblur.hooks.BlurButton
import io.github.vastcoreos.keyguardblur.util.Log
import io.github.vastcoreos.keyguardblur.util.Prefs
import io.github.vastcoreos.keyguardblur.util.isMoreSmallVersion

/**
 * 独立模块入口：锁屏按钮背景模糊。
 *
 * SystemUI 进程内两条路径二选一：
 *  - HyperOS 2.0.200 之前：Hook KeyguardBottomAreaInjector#updateLeftIcon / updateRightIcon
 *  - HyperOS 2.0.200 及之后：等 AOD 插件加载后，Hook ShortcutViewLayoutController#updateShortcutView
 */
class KeyguardBlurModule : XposedModule() {

    private companion object {
        const val TAG = "KeyguardBlur"
        const val TARGET_PACKAGE = "com.android.systemui"

        // HyperOS 2.0.200 起锁屏快捷按钮迁移到 AOD 插件
        const val AOD_PLUGIN_MAJOR = 200
        const val AOD_PLUGIN_OS = 2f
    }

    private val aodComponent = ComponentName(
        "com.miui.aod",
        "com.miui.keyguard.shortcuts.ShortcutPluginImpl"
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
        if (!Prefs.getBoolean(Prefs.KEY_BLUR, true)) {
            Log.i(TAG, "blur switch is off, skip")
            return
        }

        val loader = targetClassLoader ?: run {
            Log.e(TAG, "target classloader is null, skip")
            return
        }

        val newPluginPath = isMoreSmallVersion(AOD_PLUGIN_MAJOR, AOD_PLUGIN_OS)
        Log.i(TAG, "newPluginPath=$newPluginPath")

        if (!newPluginPath) {
            runCatching { BlurButton.init(loader) }
                .onFailure { Log.e(TAG, "install keyguard button hook failed: ${it.message}") }
        } else {
            runCatching { installPluginFactoryHook(loader) }
                .onFailure { Log.e(TAG, "install plugin hook failed: ${it.message}") }
        }
    }

    private fun installPluginFactoryHook(loader: ClassLoader) {
        loadClass("com.android.systemui.shared.plugins.PluginInstance\$PluginFactory", loader)
            .findMethod { name("createPluginContext") }
            .createAfterHook { hook ->
                runCatching {
                    val wrapper = hook.result as? ContextWrapper ?: return@runCatching
                    val componentName = hook.thisObject.getObjectFieldOrNull("componentName")
                        ?: hook.thisObject.getObjectFieldOrNull("mComponentName")
                    if (componentName == aodComponent) {
                        Log.i(TAG, "aod shortcut plugin loaded, install shortcut hooks")
                        AodBlurButton.initLoader(wrapper.classLoader)
                    }
                }.onFailure { Log.e(TAG, "plugin hook callback failed: ${it.message}") }
            }
        Log.i(TAG, "PluginFactory hook installed")
    }

    /**
     * 读取模块自己的 SharedPreferences（config.xml）；读不到就用默认值，功能不受影响。
     */
    private fun attachPrefs() {
        runCatching { Prefs.attach(getRemotePreferences(Prefs.GROUP)) }
            .onFailure { Log.w(TAG, "remote preferences unavailable: ${it.message}") }
    }
}