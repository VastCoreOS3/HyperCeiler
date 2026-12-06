package io.github.vastcoreos.dockbg

import android.app.Activity
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import io.github.vastcoreos.dockbg.util.Prefs

/**
 * 极简设置页，只用系统控件；写入 config.xml，供 system_server / SystemUI / 桌面三个进程读取。
 */
class SettingsActivity : Activity() {

    /** 通知 system_server / SystemUI 侧立刻重读，避免改完要重启桌面才生效 */
    private fun notifyDock() {
        runCatching {
            contentResolver.notifyChange(
                Uri.parse("content://io.github.vastcoreos.dockbg.provider.sharedprefs/pref"), null)
            contentResolver.notifyChange(
                Uri.parse("content://io.github.vastcoreos.dockbg.provider.sharedprefs/dock_geometry"), null)
        }
    }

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
            setPadding(0, dp(8), 0, dp(16))
        })

        addSwitch(root, getString(R.string.item_enabled), Prefs.KEY_ENABLED, true)
        addSwitch(root, getString(R.string.item_bg_enable), Prefs.KEY_BG_ENABLE, true)

        addChips(
            root, getString(R.string.item_bg_style),
            listOf(
                getString(R.string.style_system) to "1",
                getString(R.string.style_glass) to "3"
            ),
            Prefs.KEY_BG_STYLE, "1"
        )

        addSlider(root, getString(R.string.item_height), Prefs.KEY_HEIGHT, 60, 300, Prefs.DEFAULT_HEIGHT)
        addSlider(root, getString(R.string.item_margin_h), Prefs.KEY_MARGIN_H, 0, 100, Prefs.DEFAULT_MARGIN_H)
        addSlider(root, getString(R.string.item_margin_b), Prefs.KEY_MARGIN_B, 0, 100, Prefs.DEFAULT_MARGIN_B)
        addSlider(root, getString(R.string.item_radius), Prefs.KEY_RADIUS, 0, 60, Prefs.DEFAULT_RADIUS)

        addChips(
            root, getString(R.string.item_unlock_style),
            listOf(
                getString(R.string.anim_daybreak) to "daybreak",
                getString(R.string.anim_depth_flip) to "depth_flip",
                getString(R.string.anim_orbit) to "orbit_sweep",
                getString(R.string.anim_ripple) to "ripple",
                getString(R.string.anim_capsule) to "capsule_fission"
            ),
            Prefs.KEY_UNLOCK_STYLE, Prefs.DEFAULT_UNLOCK_STYLE
        )

        addSwitch(root, getString(R.string.item_all_app), Prefs.KEY_ALL_APP, true)
        addSwitch(root, getString(R.string.item_icon_title), Prefs.KEY_ICON_TITLE, false)

        root.addView(TextView(this).apply {
            text = getString(R.string.usage_desc)
            textSize = 12f
            setTextColor(Color.GRAY)
            setPadding(0, dp(26), 0, 0)
        })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun label(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 16f
        setPadding(0, dp(14), 0, dp(6))
    }

    private fun addSwitch(parent: LinearLayout, title: String, key: String, default: Boolean) {
        val view = Switch(this).apply {
            text = title
            textSize = 16f
            isChecked = sp.getBoolean(key, default)
            setPadding(0, dp(10), 0, dp(10))
            setOnCheckedChangeListener { _, checked ->
                sp.edit().putBoolean(key, checked).apply()
                notifyDock()
            }
        }
        parent.addView(view, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
    }

    private fun addChips(
        parent: LinearLayout,
        title: String,
        options: List<Pair<String, String>>,
        key: String,
        default: String
    ) {
        parent.addView(label(title))

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val chips = ArrayList<TextView>(options.size)

        fun refresh() {
            val current = sp.getString(key, default) ?: default
            chips.forEachIndexed { index, chip ->
                val selected = options[index].second == current
                chip.setTextColor(if (selected) ACCENT else Color.DKGRAY)
                chip.paint.isFakeBoldText = selected
                chip.background = android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = dp(14).toFloat()
                    setStroke(
                        dp(if (selected) 2 else 1),
                        if (selected) ACCENT else BORDER
                    )
                    setColor(if (selected) 0x142196F3 else Color.TRANSPARENT)
                }
            }
        }

        options.forEach { (text, value) ->
            val chip = TextView(this).apply {
                this.text = text
                textSize = 14f
                setPadding(dp(14), dp(7), dp(14), dp(7))
                setOnClickListener {
                    sp.edit().putString(key, value).apply()
                    notifyDock()
                    refresh()
                }
            }
            row.addView(chip, LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply {
                rightMargin = dp(10)
            })
            chips.add(chip)
        }

        parent.addView(row, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        refresh()
    }

    private fun addSlider(
        parent: LinearLayout,
        title: String,
        key: String,
        min: Int,
        max: Int,
        default: Int
    ) {
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val name = label(title)
        val value = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.GRAY)
            setPadding(0, dp(14), 0, dp(6))
        }
        header.addView(name, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
        header.addView(value)

        val seekBar = SeekBar(this).apply {
            this.max = max - min
            progress = (sp.getInt(key, default) - min).coerceIn(0, max - min)
        }

        fun render(progress: Int) {
            value.text = getString(R.string.value_dp, progress + min)
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) =
                render(progress)

            override fun onStartTrackingTouch(bar: SeekBar?) = Unit

            override fun onStopTrackingTouch(bar: SeekBar?) {
                sp.edit().putInt(key, (bar?.progress ?: 0) + min).apply()
                notifyDock()
            }
        })

        render(seekBar.progress)
        parent.addView(header, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        parent.addView(seekBar, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
    }

    private companion object {
        val ACCENT = 0xFF2196F3.toInt()
        val BORDER = 0xFFCCCCCC.toInt()
    }
}
