package io.github.vastcoreos.pkgmgr.rules

import io.github.lingqiqi5211.ezhooktool.xposed.dsl.createAfterHook
import io.github.lingqiqi5211.ezhooktool.xposed.dsl.createBeforeHook
import io.github.vastcoreos.pkgmgr.Log
import io.github.vastcoreos.pkgmgr.Prefs
import java.lang.reflect.Field
import java.lang.reflect.Method

/**
 * 包管理服务（PackageManagerService）侧的五个开关。
 *
 * 全部落在 system_server 进程，安装时才真正执行，因此改动后需要重启才生效。
 * 每个 hook 都做「类/方法找不到就跳过」，不同 Android 版本或 ROM 裁剪掉某个类时不会连累其它开关。
 */
object PackageHooks {

    private const val TAG = "PkgHooks"

    /** InstallFlags.INSTALL_SUPPRESS_SDK_VERSION_CHECK，允许装 targetSdk 低于最低要求（23）的包 */
    private const val INSTALL_SUPPRESS_SDK_VERSION_CHECK = 0x01000000

    @Volatile
    private var packageInstalling = false

    fun install(classLoader: ClassLoader) {
        val enabled = listOf(
            "低API校验" to Prefs.getBoolean(Prefs.KEY_LOW_API, false),
            "持久性检查" to Prefs.getBoolean(Prefs.KEY_PERSISTENT, false),
            "验证代理" to Prefs.getBoolean(Prefs.KEY_VERIFY_AGENT, false),
            "隔离检查" to Prefs.getBoolean(Prefs.KEY_ISOLATION, false),
            "系统应用更新" to Prefs.getBoolean(Prefs.KEY_UPDATE_SYSTEM, false)
        )
        Log.i(TAG, "install in system_server: " + enabled.joinToString { "${it.first}=${it.second}" })

        if (Prefs.getBoolean(Prefs.KEY_LOW_API, false)) hookLowApiCheck(classLoader)
        if (Prefs.getBoolean(Prefs.KEY_PERSISTENT, false)) hookPersistent(classLoader)
        if (Prefs.getBoolean(Prefs.KEY_VERIFY_AGENT, false)) hookVerificationAgent(classLoader)
        if (Prefs.getBoolean(Prefs.KEY_ISOLATION, false)) hookIsolationViolation(classLoader)
        if (Prefs.getBoolean(Prefs.KEY_UPDATE_SYSTEM, false)) hookUpdateSystemApp(classLoader)
    }

    /** 禁用低 API 校验：安装时给 InstallArgs 塞上 SUPPRESS_SDK_VERSION_CHECK 标志。 */
    private fun hookLowApiCheck(classLoader: ClassLoader) {
        val helper = findClass(classLoader, "com.android.server.pm.InstallPackageHelper") ?: return
        val method = findMethod(helper, "preparePackage", 1)
            ?: findMethod(helper, "preparePackageLI", 1)
            ?: return logMissing("低API校验", "InstallPackageHelper#preparePackage(LI)")
        method.createBeforeHook { param ->
            runCatching {
                val request = param.args.getOrNull(0) ?: return@createBeforeHook
                val args = getFieldValue(request, "mInstallArgs") ?: return@createBeforeHook
                val flags = (getFieldValue(args, "mInstallFlags") as? Int) ?: return@createBeforeHook
                setFieldValue(args, "mInstallFlags", flags or INSTALL_SUPPRESS_SDK_VERSION_CHECK)
            }.onFailure { Log.w(TAG, "低API校验 注入失败", it) }
        }
        Log.i(TAG, "低API校验 hooked: ${method.declaringClass.name}#${method.name}")
    }

    /** 禁用持久性检查：只在实际安装过程中把 isPersistent 的答案改掉，不影响已装应用的运行状态。 */
    private fun hookPersistent(classLoader: ClassLoader) {
        val packageSetting = findClass(classLoader, "com.android.server.pm.PackageSetting")
        if (packageSetting != null) {
            findMethod(packageSetting, "isPersistent", 0)?.let { method ->
                method.createAfterHook { param ->
                    if (param.result == true && packageInstalling) param.result = false
                }
                Log.i(TAG, "持久性检查 hooked: ${method.declaringClass.name}#isPersistent")
            }
        } else {
            Log.w(TAG, "未找到 PackageSetting，跳过持久性检查")
        }

        val helper = findClass(classLoader, "com.android.server.pm.InstallPackageHelper") ?: return
        val install = findMethod(helper, "preparePackage", 1) ?: findMethod(helper, "preparePackageLI", 1)
        install?.createBeforeHook { packageInstalling = true }
        install?.createAfterHook { packageInstalling = false }
    }

    /** 禁用安装包验证代理：让 isVerificationEnabled 恒定返回 false。 */
    private fun hookVerificationAgent(classLoader: ClassLoader) {
        val candidates = listOf(
            "com.android.server.pm.VerifyingSession",
            "com.android.server.pm.VerificationParams",
            "com.android.server.pm.PackageManagerService"
        )
        for (name in candidates) {
            val clazz = findClass(classLoader, name) ?: continue
            val method = findMethod(clazz, "isVerificationEnabled", 0) ?: continue
            method.createBeforeHook { param -> param.result = false }
            Log.i(TAG, "验证代理 hooked: $name#isVerificationEnabled")
            return
        }
        logMissing("验证代理", "isVerificationEnabled")
    }

    /** 禁用隔离应用检查：跳过 verifyIsolationViolation 的校验。 */
    private fun hookIsolationViolation(classLoader: ClassLoader) {
        val clazz = findClass(classLoader, "com.android.server.pm.PackageManagerServiceImpl") ?: return
        val method = findMethod(clazz, "verifyIsolationViolation", 2)
            ?: return logMissing("隔离检查", "verifyIsolationViolation")
        method.createBeforeHook { param -> param.result = null }
        Log.i(TAG, "隔离检查 hooked: verifyIsolationViolation")
    }

    /** 允许安装 / 更新系统应用：canBeUpdate 直接放行。 */
    private fun hookUpdateSystemApp(classLoader: ClassLoader) {
        val clazz = findClass(classLoader, "com.android.server.pm.PackageManagerServiceImpl") ?: return
        val method = findMethod(clazz, "canBeUpdate", 1)
            ?: return logMissing("系统应用更新", "canBeUpdate")
        method.createBeforeHook { param -> param.result = null }
        Log.i(TAG, "系统应用更新 hooked: canBeUpdate")
    }

    // ---- 反射小工具（system_server 里不能依赖任何应用侧类） ----

    private fun findClass(classLoader: ClassLoader, name: String): Class<*>? =
        runCatching { Class.forName(name, false, classLoader) }
            .onFailure { Log.w(TAG, "未找到类 $name") }
            .getOrNull()

    /**
     * 按名字 + 参数个数找方法，参数类型不写死：不同 Android 版本的参数类名会变，
     * 只要名字与个数唯一就够用，避免版本分支越写越多。
     */
    private fun findMethod(clazz: Class<*>, name: String, paramCount: Int): Method? {
        val all = clazz.declaredMethods.filter { it.name == name }
        val exact = all.firstOrNull { it.parameterCount == paramCount }
        if (exact != null) return exact
        val any = all.firstOrNull()
        if (any != null) Log.w(TAG, "$name 参数个数不匹配，仍尝试 hook")
        return any
    }

    private fun getFieldValue(target: Any, name: String): Any? = runCatching {
        findField(target.javaClass, name)?.get(target)
    }.getOrNull()

    private fun setFieldValue(target: Any, name: String, value: Any?) {
        runCatching {
            findField(target.javaClass, name)?.set(target, value)
        }.getOrElse {
            Log.w(TAG, "写字段 $name 失败", it)
            return
        }
    }

    private fun findField(clazz: Class<*>, name: String): Field? {
        var current: Class<*>? = clazz
        while (current != null && current != Any::class.java) {
            runCatching {
                return current.getDeclaredField(name).apply { isAccessible = true }
            }
            current = current.superclass
        }
        return null
    }

    private fun logMissing(feature: String, target: String) {
        Log.w(TAG, "$feature 找不到 $target，跳过（可能该 ROM 已裁剪或版本不同）")
    }
}