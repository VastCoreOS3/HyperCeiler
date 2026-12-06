package io.github.vastcoreos.pkgmgr

import android.content.Context
import android.content.SharedPreferences

/** 配置读写：system_server 侧通过 LSPosed remote prefs 读同一份 config.xml。 */
object Prefs {

    const val GROUP = "config"

    /** 禁用低 API 校验（允许安装 targetSdk < 23 的应用） */
    const val KEY_LOW_API = "system_framework_disable_low_api_check"

    /** 禁用持久性检查（允许安装声明 persistent 的应用） */
    const val KEY_PERSISTENT = "system_framework_disable_persistent"

    /** 禁用安装包验证代理（如 Play 保护机制） */
    const val KEY_VERIFY_AGENT = "system_framework_disable_verification_agent"

    /** 禁用隔离应用检查（允许第三方应用安装系统应用） */
    const val KEY_ISOLATION = "system_framework_core_patch_bypass_isolation_violation"

    /** 允许安装 / 更新系统应用 */
    const val KEY_UPDATE_SYSTEM = "system_framework_core_patch_allow_update_system_app"

    @Volatile
    private var prefs: SharedPreferences? = null

    fun attach(sp: SharedPreferences?) {
        prefs = sp
    }

    fun attach(context: Context) {
        prefs = context.getSharedPreferences(GROUP, Context.MODE_PRIVATE)
    }

    fun getBoolean(key: String, def: Boolean): Boolean =
        runCatching { prefs?.getBoolean(key, def) ?: def }.getOrDefault(def)

    fun putBoolean(key: String, value: Boolean) {
        runCatching { prefs?.edit()?.putBoolean(key, value)?.apply() }
    }
}
