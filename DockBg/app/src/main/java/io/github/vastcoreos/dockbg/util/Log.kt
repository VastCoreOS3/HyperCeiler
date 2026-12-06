package io.github.vastcoreos.dockbg.util

import android.util.Log as ALog

/** 统一日志，保持与原 ModuleLog/XposedLog 相同的调用形状。 */
object Log {

    private const val PREFIX = "DockBg"

    @JvmStatic
    fun d(msg: String) = ALog.d(PREFIX, msg)
    @JvmStatic
    fun d(tag: String, msg: String) = ALog.d("$PREFIX/$tag", msg)
    @JvmStatic
    fun d(tag: String, pkg: String, msg: String) = ALog.d("$PREFIX/$tag", "[$pkg] $msg")

    @JvmStatic
    fun i(msg: String) = ALog.i(PREFIX, msg)
    @JvmStatic
    fun i(tag: String, msg: String) = ALog.i("$PREFIX/$tag", msg)
    @JvmStatic
    fun i(tag: String, pkg: String, msg: String) = ALog.i("$PREFIX/$tag", "[$pkg] $msg")

    @JvmStatic
    fun w(msg: String) = ALog.w(PREFIX, msg)
    @JvmStatic
    fun w(tag: String, msg: String) = ALog.w("$PREFIX/$tag", msg)
    @JvmStatic
    fun w(tag: String, pkg: String, msg: String) = ALog.w("$PREFIX/$tag", "[$pkg] $msg")
    @JvmStatic
    fun w(tag: String, msg: String, tr: Throwable) = ALog.w("$PREFIX/$tag", msg, tr)
    @JvmStatic
    fun w(tag: String, pkg: String, msg: String, tr: Throwable) = ALog.w("$PREFIX/$tag", "[$pkg] $msg", tr)

    @JvmStatic
    fun e(msg: String) = ALog.e(PREFIX, msg)
    @JvmStatic
    fun e(tag: String, msg: String) = ALog.e("$PREFIX/$tag", msg)
    @JvmStatic
    fun e(tag: String, pkg: String, msg: String) = ALog.e("$PREFIX/$tag", "[$pkg] $msg")
    @JvmStatic
    fun e(tag: String, msg: String, tr: Throwable) = ALog.e("$PREFIX/$tag", msg, tr)
    @JvmStatic
    fun e(tag: String, pkg: String, msg: String, tr: Throwable) = ALog.e("$PREFIX/$tag", "[$pkg] $msg", tr)
}
