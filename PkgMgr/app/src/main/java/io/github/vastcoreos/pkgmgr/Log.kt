package io.github.vastcoreos.pkgmgr

import android.util.Log as AndroidLog

/** 统一日志出口，前缀固定，方便 logcat 过滤。 */
object Log {

    private const val PREFIX = "PkgMgr"

    fun d(tag: String, message: String) {
        runCatching { AndroidLog.d("$PREFIX.$tag", message) }
    }

    fun i(tag: String, message: String) {
        runCatching { AndroidLog.i("$PREFIX.$tag", message) }
    }

    fun w(tag: String, message: String, throwable: Throwable? = null) {
        runCatching { AndroidLog.w("$PREFIX.$tag", message, throwable) }
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        runCatching { AndroidLog.e("$PREFIX.$tag", message, throwable) }
    }
}
