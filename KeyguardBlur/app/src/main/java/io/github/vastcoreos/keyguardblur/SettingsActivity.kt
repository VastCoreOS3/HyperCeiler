package io.github.vastcoreos.keyguardblur

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import io.github.vastcoreos.keyguardblur.util.Prefs

/**
 * 极简设置页：只用系统控件。
 * 所有开关写入 config.xml，SystemUI 进程通过 getRemotePreferences("config") 读取。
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
            setPadding(0, dp(8), 0, dp(20))
        })

        addSwitch(root, getString(R.string.item_enabled), Prefs.KEY_ENABLED)
        addSwitch(root, getString(R.string.item_blur), Prefs.KEY_BLUR)
        addSwitch(root, getString(R.string.item_hyper_blur), Prefs.KEY_HYPER_BLUR)

        addSectionTitle(root, getString(R.string.section_color))
        addColorRow(root)

        addSectionTitle(root, getString(R.string.section_radius))
        addRadiusRow(root)

        root.addView(TextView(this).apply {
            text = getString(R.string.usage_desc)
            textSize = 12f
            setTextColor(Color.GRAY)
            setPadding(0, dp(26), 0, 0)
        })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun addSectionTitle(parent: LinearLayout, text: String) {
        parent.addView(TextView(this).apply {
            this.text = text
            textSize = 15f
            setTextColor(Color.GRAY)
            setPadding(0, dp(18), 0, dp(10))
        })
    }

    private fun addSwitch(parent: LinearLayout, label: String, key: String) {
        val view = Switch(this).apply {
            text = label
            textSize = 16f
            isChecked = sp.getBoolean(key, true)
            setPadding(0, dp(10), 0, dp(10))
            setOnCheckedChangeListener { _, checked ->
                sp.edit().putBoolean(key, checked).apply()
            }
        }
        parent.addView(view, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
    }

    private fun addColorRow(parent: LinearLayout) {
        val presets = listOf(
            0,                    // 无背景色（完全透明）
            DEFAULT_WHITE,        // 浅白
            DEFAULT_BLACK,        // 深黑
            DEFAULT_GRAY,         // 灰
            DEFAULT_BLUE          // 蓝
        )

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val squares = ArrayList<View>(presets.size)

        fun refresh() {
            val current = sp.getInt(Prefs.KEY_BG_COLOR, Prefs.DEFAULT_BG_COLOR)
            squares.forEachIndexed { index, view ->
                val shape = view.background as GradientDrawable
                val selected = presets[index] == current
                shape.setStroke(
                    dp(if (selected) 3 else 1),
                    if (selected) SELECTED_COLOR else BORDER_COLOR
                )
            }
        }

        presets.forEach { color ->
            val square = View(this).apply {
                background = GradientDrawable().apply {
                    cornerRadius = dp(8).toFloat()
                    setColor(if (color == 0) Color.TRANSPARENT else color)
                    setStroke(dp(1), BORDER_COLOR)
                }
                setOnClickListener {
                    sp.edit().putInt(Prefs.KEY_BG_COLOR, color).apply()
                    refresh()
                }
            }
            row.addView(
                square,
                LinearLayout.LayoutParams(dp(44), dp(44)).apply { rightMargin = dp(12) }
            )
            squares.add(square)
        }

        parent.addView(row, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        refresh()
    }

    private fun addRadiusRow(parent: LinearLayout) {
        val valueText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.GRAY)
        }

        val seekBar = SeekBar(this).apply {
            max = MAX_RADIUS - MIN_RADIUS
            progress = sp.getInt(Prefs.KEY_RADIUS, Prefs.DEFAULT_RADIUS) - MIN_RADIUS
            setPadding(0, dp(10), 0, dp(10))
        }

        fun render(radius: Int) {
            valueText.text = getString(R.string.radius_value, radius)
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                render(progress + MIN_RADIUS)
            }

            override fun onStartTrackingTouch(bar: SeekBar?) = Unit

            override fun onStopTrackingTouch(bar: SeekBar?) {
                val radius = (bar?.progress ?: 0) + MIN_RADIUS
                sp.edit().putInt(Prefs.KEY_RADIUS, radius).apply()
            }
        })

        render(seekBar.progress + MIN_RADIUS)
        parent.addView(seekBar, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        parent.addView(valueText)
    }

    private companion object {
        const val MIN_RADIUS = 10
        const val MAX_RADIUS = 60

        const val DEFAULT_WHITE = 0x3CFFFFFF
        const val DEFAULT_BLACK = 0x3C000000
        const val DEFAULT_GRAY = 0x3C808080
        const val DEFAULT_BLUE = 0x3C2196F3

        val SELECTED_COLOR = 0xFF2196F3.toInt()
        val BORDER_COLOR = 0xFFCCCCCC.toInt()
    }
}