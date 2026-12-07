package com.suzyndep.gamespace

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.*
import java.io.File
import java.util.Locale

class MainActivity : Activity() {

    private val bg = Color.rgb(12, 10, 18)
    private val panel = Color.rgb(31, 22, 39)
    private val pink = Color.rgb(255, 75, 160)
    private val white = Color.WHITE

    private lateinit var root: LinearLayout
    private lateinit var info: TextView
    private lateinit var gameList: LinearLayout
    private lateinit var gameCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildUi()
        refreshInfo()
        loadGames()
    }

    private fun card(): GradientDrawable =
        GradientDrawable().apply {
            setColor(panel)
            cornerRadius = 28f
            setStroke(1, Color.rgb(80, 42, 72))
        }

    private fun text(
        value: String,
        size: Float,
        color: Int = white,
        bold: Boolean = false
    ) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun button(label: String, action: () -> Unit) =
        Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(white)
            background = GradientDrawable().apply {
                setColor(Color.rgb(139, 39, 95))
                cornerRadius = 22f
            }
            setOnClickListener { action() }
        }

    private fun gap(height: Int) {
        root.addView(View(this), LinearLayout.LayoutParams(1, height))
    }

    private fun buildUi() {
        val scroll = ScrollView(this)

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 30)
            setBackgroundColor(bg)
        }

        scroll.addView(root)
        setContentView(scroll)

        root.addView(text("SUZYNDEP", 14f, pink, true))
        root.addView(text("GAME SPACE", 31f, white, true))
        root.addView(text("V2.1 • GAMING CONTROL CENTER", 11f, Color.LTGRAY))

        gap(22)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            background = card()
        }

        hero.addView(text("WELCOME PLAYER", 12f, pink, true))
        hero.addView(text("Your games. Your control.", 21f, white, true))
        hero.addView(text("Gaming Hub • Device Monitor • Game Tools", 12f, Color.LTGRAY))
        root.addView(hero)

        gap(22)

        root.addView(text("MY GAME LIBRARY", 14f, pink, true))
        gameCount = text("Scanning installed games...", 12f, Color.LTGRAY)
        root.addView(gameCount)

        gap(10)

        gameList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        root.addView(gameList)

        root.addView(button("REFRESH GAME LIBRARY") {
            loadGames()
        })

        gap(22)

        root.addView(text("DEVICE MONITOR", 14f, pink, true))

        val monitor = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            background = card()
        }

        info = text("Loading device information...", 14f)
        monitor.addView(info)
        monitor.addView(button("REFRESH MONITOR") {
            refreshInfo()
        })

        root.addView(monitor)

        gap(22)

        root.addView(text("GAME TOOLS", 14f, pink, true))

        val tools = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            background = card()
        }

        tools.addView(button("DISPLAY SETTINGS") {
            startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
        })

        tools.addView(button("DO NOT DISTURB SETTINGS") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        })

        tools.addView(button("APP PERMISSIONS") {
            startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.parse("package:$packageName")
                )
            )
        })

        root.addView(tools)

        gap(22)

        root.addView(
            text(
                "SUZYNDEP GAME SPACE • V2.1",
                11f,
                Color.LTGRAY
            )
        )
    }

    private fun loadGames() {
        gameList.removeAllViews()

        val games = try {
            packageManager.getInstalledApplications(0)
                .filter { app ->
                    packageManager.getLaunchIntentForPackage(app.packageName) != null &&
                    (
                        app.category == android.content.pm.ApplicationInfo.CATEGORY_GAME ||
                        app.packageName == "com.mobile.legends"
                    )
                }
                .distinctBy { it.packageName }
                .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }
        } catch (_: Exception) {
            emptyList()
        }

        gameCount.text = "${games.size} game(s) detected"

        if (games.isEmpty()) {
            gameList.addView(
                text(
                    "Belum ada game yang terdeteksi. Kamu tetap bisa menjalankan Mobile Legends jika sudah terpasang.",
                    13f,
                    Color.LTGRAY
                )
            )
        }

        games.forEach { app ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(14, 12, 14, 12)
                background = card()
            }

            val icon = ImageView(this).apply {
                setImageDrawable(packageManager.getApplicationIcon(app))
                layoutParams = LinearLayout.LayoutParams(52, 52)
            }

            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(12, 0, 8, 0)
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            }

            details.addView(
                text(
                    packageManager.getApplicationLabel(app).toString(),
                    15f,
                    white,
                    true
                )
            )

            details.addView(
                text(app.packageName, 9f, Color.LTGRAY)
            )

            val play = Button(this).apply {
                text = "PLAY"
                isAllCaps = false
                setTextColor(white)
                background = GradientDrawable().apply {
                    setColor(Color.rgb(139, 39, 95))
                    cornerRadius = 18f
                }
                setOnClickListener { launchGame(app.packageName) }
            }

            item.addView(icon)
            item.addView(details)
            item.addView(play)

            gameList.addView(item)

            val spacer = View(this)
            gameList.addView(spacer, LinearLayout.LayoutParams(1, 9))
        }
    }

    private fun launchGame(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)

        if (intent != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "Game tidak dapat dibuka.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun refreshInfo() {
        if (!::info.isInitialized) return

        val bm = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val battery = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)

        val batteryIntent = registerReceiver(
            null,
            android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val temperature =
            batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1

        val temp = if (temperature >= 0) {
            String.format(Locale.US, "%.1f°C", temperature / 10f)
        } else {
            "Unavailable"
        }

        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memory)

        val total = memory.totalMem / (1024 * 1024)
        val available = memory.availMem / (1024 * 1024)
        val used = total - available

        val cpu = try {
            val file = File("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq")
            if (file.canRead()) {
                "${file.readText().trim().toLong() / 1000} MHz"
            } else {
                "Not accessible"
            }
        } catch (_: Exception) {
            "Not accessible"
        }

        val refreshRate = windowManager.defaultDisplay.refreshRate

        info.text =
            "Battery: $battery%\n" +
            "Battery temperature: $temp\n" +
            "RAM used: $used MB / $total MB\n" +
            "RAM available: $available MB\n" +
            "CPU core 0: $cpu\n" +
            "Display refresh: $refreshRate Hz\n" +
            "GPU: System driver information"

        Toast.makeText(this, "Monitor updated", Toast.LENGTH_SHORT).show()
    }
}
