package com.suzyndep.gamespace

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import java.io.File
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(16, 11, 22)
    private val panel = Color.rgb( thirty(), 22, 39)
    private val pink = Color.rgb(255, 105, 180)
    private val white = Color.WHITE
    private lateinit var info: TextView
    private lateinit var status: TextView

    private fun thirty() =  thirtyValue()
    private fun thirtyValue() = 31

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildUi()
        refreshInfo()
    }

    private fun card(): GradientDrawable = GradientDrawable().apply {
        setColor(panel); cornerRadius = 28f
        setStroke(1, Color.rgb(77, 43, 69))
    }

    private fun text(value: String, size: Float, color: Int = white, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun button(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(white)
            background = GradientDrawable().apply {
                setColor(Color.rgb(126, 42, 91)); cornerRadius = 24f
            }
            setOnClickListener { action() }
        }

    private fun buildUi() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 24, 22, 28)
            setBackgroundColor(bg)
        }
        scroll.addView(root)
        setContentView(scroll)

        root.addView(text("SUZYNDEP", 14f, pink, true))
        root.addView(text("GAME SPACE", 30f, white, true))
        root.addView(text("V1.0  •  MOBILE LEGENDS EDITION", 11f, Color.LTGRAY))
        addGap(root, 22)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(20,20,20,20)
            background = card()
        }
        hero.addView(text("WELCOME, PLAYER", 12f, pink, true))
        hero.addView(text("Your gaming control center.", 19f, white, true))
        hero.addView(text("Galaxy A05s • Snapdragon 680 / Adreno 610", 12f, Color.LTGRAY))
        root.addView(hero)
        addGap(root, 16)

        root.addView(text("MY GAME", 13f, pink, true))
        val game = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(18,16,18,16); background = card()
        }
        game.addView(text("Mobile Legends: Bang Bang", 18f, white, true))
        game.addView(text("com.mobile.legends", 11f, Color.LTGRAY))
        game.addView(button("LAUNCH MOBILE LEGENDS") { launchMl() })
        root.addView(game)
        addGap(root, 16)

        root.addView(text("DEVICE MONITOR", 13f, pink, true))
        val monitor = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(18,16,18,16); background = card()
        }
        info = text("Loading device information…", 14f)
        monitor.addView(info)
        monitor.addView(button("REFRESH MONITOR") { refreshInfo() })
        root.addView(monitor)
        addGap(root, 16)

        root.addView(text("GAME TOOLS", 13f, pink, true))
        val tools = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(18,16,18,16); background = card()
        }
        tools.addView(button("DISPLAY / REFRESH RATE SETTINGS") {
            startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
        })
        tools.addView(button("DO NOT DISTURB SETTINGS") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        })
        tools.addView(button("APP INFO / PERMISSIONS") {
            val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:$packageName"))
            startActivity(i)
        })
        tools.addView(button("ANDROID WRITE SETTINGS ACCESS") {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                    Uri.parse("package:$packageName")))
            }
        })
        root.addView(tools)
        addGap(root, 16)

        status = text("SuzynDep • Made for smoother sessions", 11f, Color.LTGRAY)
        root.addView(status)
    }

    private fun addGap(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, height))
    }

    private fun launchMl() {
        val intent = packageManager.getLaunchIntentForPackage("com.mobile.legends")
        if (intent != null) startActivity(intent)
        else Toast.makeText(this, "Mobile Legends belum terdeteksi.", Toast.LENGTH_LONG).show()
    }

    private fun refreshInfo() {
        if (!::info.isInitialized) return
        val bm = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val battery = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val sticky = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val tempTenths = sticky?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val temp = if (tempTenths >= 0) String.format(Locale.US, "%.1f°C", tempTenths / 10f) else "Unavailable"

        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mem = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mem)
        val total = mem.totalMem / (1024 * 1024)
        val available = mem.availMem / (1024 * 1024)
        val used = total - available

        val cpu = try {
            val f = File("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq")
            if (f.canRead()) "${f.readText().trim().toLong() / 1000} MHz" else "Not accessible"
        } catch (_: Exception) { "Not accessible" }

        info.text = "Battery: $battery%\nBattery temperature: $temp\nRAM used: $used MB / $total MB\nRAM available: $available MB\nCPU core 0 frequency: $cpu\nDisplay refresh: ${if (Build.VERSION.SDK_INT >= 23) windowManager.defaultDisplay.refreshRate else "N/A"} Hz\nGPU: Adreno details depend on system driver"
        status.text = "Updated just now • Values are read-only"
    }
}
