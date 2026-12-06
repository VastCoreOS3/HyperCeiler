package io.github.vastcoreos.datadisplay

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import io.github.vastcoreos.datadisplay.util.Prefs

/**
 * 极简设置页：只用系统控件，不依赖 AppCompat / Miuix。
 * 勾选结果写入 config.xml，SystemUI 进程通过 getRemotePreferences("config") 读取。
 */
class SettingsActivity : Activity() {

    private val sp by lazy { getSharedPreferences(Prefs.GROUP, MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = getString(R.string.app_name)

        val density = resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(28))
        }

        root.addView(TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 22f
        })

        root.addView(TextView(this).apply {
            text = getString(R.string.settings_desc)
            textSize = 13f
            setTextColor(Color.GRAY)
            setPadding(0, dp(8), 0, dp(20))
        })

        addSwitch(root, getString(R.string.item_enabled), Prefs.KEY_ENABLED)
        addSwitch(root, getString(R.string.item_brightness), Prefs.KEY_BRIGHTNESS)
        addSwitch(root, getString(R.string.item_volume), Prefs.KEY_VOLUME)

        root.addView(TextView(this).apply {
            text = getString(R.string.usage_desc)
            textSize = 12f
            setTextColor(Color.GRAY)
            setPadding(0, dp(24), 0, 0)
        })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun addSwitch(parent: LinearLayout, label: String, key: String) {
        val density = resources.displayMetrics.density
        val view = Switch(this).apply {
            text = label
            textSize = 16f
            isChecked = sp.getBoolean(key, true)
            setPadding(0, (12 * density).toInt(), 0, (12 * density).toInt())
            setOnCheckedChangeListener { _, checked ->
                sp.edit().putBoolean(key, checked).apply()
            }
        }
        parent.addView(view, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
    }
}