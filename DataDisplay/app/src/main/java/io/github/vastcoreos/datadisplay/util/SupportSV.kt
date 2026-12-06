package io.github.vastcoreos.datadisplay.util

/**
 * 是否支持超级音量（音量可超过 100%），对应属性 ro.vendor.audio.volume_super_index_add。
 */
val mSupportSV: Boolean by lazy {
    getPropInt("ro.vendor.audio.volume_super_index_add", 0) != 0
}