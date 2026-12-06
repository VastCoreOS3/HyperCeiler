package io.github.vastcoreos.keyguardblur.util

import android.util.Log as ALog

/**
 * 统一日志输出，默认 tag 为 DataDisplay。
 * 与原 HyperCeiler 的 XposedLog 保持同名同签名，方便功能代码零改动。
 */
object Log {

    private const val PREFIX = "DataDisplay"

    fun d(msg: String) = ALog.d(PREFIX, msg)
    fun d(tag: String, msg: String) = ALog.d("$PREFIX/$tag", msg)

    fun i(msg: String) = ALog.i(PREFIX, msg)
    fun i(tag: String, msg: String) = ALog.i("$PREFIX/$tag", msg)

    fun w(msg: String) = ALog.w(PREFIX, msg)
    fun w(tag: String, msg: String) = ALog.w("$PREFIX/$tag", msg)
    fun w(tag: String, msg: String, tr: Throwable) = ALog.w("$PREFIX/$tag", msg, tr)

    fun e(msg: String) = ALog.e(PREFIX, msg)
    fun e(tag: String, msg: String) = ALog.e("$PREFIX/$tag", msg)
    fun e(tag: String, msg: String, tr: Throwable) = ALog.e("$PREFIX/$tag", msg, tr)
    fun e(tag: String, msg: String, e: Exception) = ALog.e("$PREFIX/$tag", msg, e)
}