package io.github.vastcoreos.pkgmgr

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

/**
 * 极简设置页：只放五个开关，直接写 config.xml，system_server 启动时读一次。
 */
class SettingsActivity : Activity() {

    private val sp by lazy { getSharedPreferences(Prefs.GROUP, MODE_PRIVATE) }
    private val density by lazy { resources.displayMetrics.density }
    private fun dp(value: Int) = (value * density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = getString(R.string.app_name)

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
            setPadding(0, dp(8), 0, dp(12))
        })

        addSwitch(root, getString(R.string.item_low_api), getString(R.string.item_low_api_desc), Prefs.KEY_LOW_API)
        addSwitch(root, getString(R.string.item_persistent), getString(R.string.item_persistent_desc), Prefs.KEY_PERSISTENT)
        addSwitch(root, getString(R.string.item_verify_agent), getString(R.string.item_verify_agent_desc), Prefs.KEY_VERIFY_AGENT)
        addSwitch(root, getString(R.string.item_isolation), getString(R.string.item_isolation_desc), Prefs.KEY_ISOLATION)
        addSwitch(root, getString(R.string.item_update_system), getString(R.string.item_update_system_desc), Prefs.KEY_UPDATE_SYSTEM)

        root.addView(TextView(this).apply {
            text = getString(R.string.usage_desc)
            textSize = 12f
            setTextColor(Color.GRAY)
            setPadding(0, dp(26), 0, 0)
        })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun addSwitch(parent: LinearLayout, title: String, summary: String, key: String) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(12), 0, dp(12))
        }

        container.addView(Switch(this).apply {
            text = title
            textSize = 16f
            isChecked = sp.getBoolean(key, false)
            setOnCheckedChangeListener { _, checked ->
                sp.edit().putBoolean(key, checked).apply()
            }
        })

        container.addView(TextView(this).apply {
            text = summary
            textSize = 12f
            setTextColor(Color.GRAY)
        })

        parent.addView(container, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
    }
}