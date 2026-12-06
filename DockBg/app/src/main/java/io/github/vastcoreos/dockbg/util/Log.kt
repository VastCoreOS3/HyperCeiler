package io.github.vastcoreos.dockbg.util

import android.util.Log as ALog

/** 统一日志，保持与原 ModuleLog/XposedLog 相同的调用形状。 */
object Log {

    private const val PREFIX = "DockBg"

    fun d(msg: String) = ALog.d(PREFIX, msg)
    fun d(tag: String, msg: String) = ALog.d("$PREFIX/$tag", msg)
    fun d(tag: String, pkg: String, msg: String) = ALog.d("$PREFIX/$tag", "[$pkg] $msg")

    fun i(msg: String) = ALog.i(PREFIX, msg)
    fun i(tag: String, msg: String) = ALog.i("$PREFIX/$tag", msg)
    fun i(tag: String, pkg: String, msg: String) = ALog.i("$PREFIX/$tag", "[$pkg] $msg")

    fun w(msg: String) = ALog.w(PREFIX, msg)
    fun w(tag: String, msg: String) = ALog.w("$PREFIX/$tag", msg)
    fun w(tag: String, pkg: String, msg: String) = ALog.w("$PREFIX/$tag", "[$pkg] $msg")
    fun w(tag: String, msg: String, tr: Throwable) = ALog.w("$PREFIX/$tag", msg, tr)
    fun w(tag: String, pkg: String, msg: String, tr: Throwable) = ALog.w("$PREFIX/$tag", "[$pkg] $msg", tr)

    fun e(msg: String) = ALog.e(PREFIX, msg)
    fun e(tag: String, msg: String) = ALog.e("$PREFIX/$tag", msg)
    fun e(tag: String, pkg: String, msg: String) = ALog.e("$PREFIX/$tag", "[$pkg] $msg")
    fun e(tag: String, msg: String, tr: Throwable) = ALog.e("$PREFIX/$tag", msg, tr)
    fun e(tag: String, pkg: String, msg: String, tr: Throwable) = ALog.e("$PREFIX/$tag", "[$pkg] $msg", tr)
}
