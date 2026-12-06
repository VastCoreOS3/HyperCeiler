package io.github.vastcoreos.datadisplay.util

import android.annotation.SuppressLint
import android.content.Context
import android.util.DisplayMetrics
import android.util.TypedValue
import android.view.View
import java.util.WeakHashMap
import java.util.concurrent.ConcurrentHashMap

/**
 * 资源 id 按名字查找 + dp 换算，替代原 HyperCeiler 的 ResourceViewUtils。
 */

private val resIdCacheLock = Any()
private val resIdCacheByResources = WeakHashMap<android.content.res.Resources, ConcurrentHashMap<String, Int>>()

@SuppressLint("DiscouragedApi")
fun android.content.res.Resources.getIdByName(
    name: String,
    type: String,
    packageName: String
): Int {
    val map = synchronized(resIdCacheLock) {
        resIdCacheByResources.getOrPut(this) { ConcurrentHashMap(32) }
    }
    val key = "$packageName:$type/$name"
    map[key]?.let { return it }
    val id = getIdentifier(name, type, packageName)
    if (id != 0) map[key] = id
    return id
}

@SuppressLint("DiscouragedApi")
fun Context.getIdByName(
    name: String,
    type: String = "id",
    packageName: String = this.packageName
): Int = resources.getIdByName(name, type, packageName)

fun View.findViewByIdName(name: String): View? {
    val viewId = context.getIdByName(name)
    return if (viewId != 0) findViewById(viewId) else null
}

fun dpToPx(dp: Float, metrics: DisplayMetrics): Float =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, metrics)