package ru.parfumray.mikhailtv

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(16, 20, 17)
    private val olive = Color.rgb(126, 137, 67)
    private val gold = Color.rgb(199, 170, 103)
    private val cream = Color.rgb(239, 235, 218)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        buildScreen()
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(42, 26, 42, 26)
            setBackgroundColor(bg)
            gravity = Gravity.CENTER
        }
        val brand = TextView(this).apply {
            text = "PARFUM RAY  /  MIKHAIL TV"
            textSize = 17f
            letterSpacing = .20f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }
        page.addView(brand, LinearLayout.LayoutParams(-1, 44))
        val heading = TextView(this).apply {
            text = "ЦЕНТРАЛЬНОЕ ТВ"
            textSize = 30f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setTextColor(cream)
            gravity = Gravity.CENTER
        }
        page.addView(heading, LinearLayout.LayoutParams(-1, 58))
        val subtitle = TextView(this).apply {
            text = "Ваш телевизор. Ваши приложения. Ничего лишнего."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        page.addView(subtitle, LinearLayout.LayoutParams(-1, 34))

        val grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        val rows = listOf(
            listOf(Tile("▶", "YouTube", Action.APP, "YouTube"), Tile("🚀", "Ускорение", Action.CLEAN, ""), Tile("⚙", "Настройки", Action.SETTINGS, "")),
            listOf(Tile("＋", "Добавить приложение", Action.PICK, ""), Tile("▣", "Центральное ТВ", Action.APP, "Центральное ТВ"), Tile("◉", "Zona", Action.APP, "Zona")),
            listOf(Tile("▶", "VK Видео", Action.APP, "VK Видео"))
        )
        rows.forEach { row ->
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            row.forEach { tile ->
                val card = tileView(tile)
                val lp = LinearLayout.LayoutParams(0, 112, 1f).apply { setMargins(9, 9, 9, 9) }
                line.addView(card, lp)
            }
            if (row.size == 1) {
                line.addView(View(this), LinearLayout.LayoutParams(0, 112, 1f))
                line.addView(View(this), LinearLayout.LayoutParams(0, 112, 1f))
            }
            grid.addView(line, LinearLayout.LayoutParams(-1, 130))
        }
        page.addView(grid, LinearLayout.LayoutParams(-1, 420))
        val footer = TextView(this).apply {
            text = "MIKHAIL TV 1.0   •   PARFUM RAY"
            textSize = 12f
            setTextColor(olive)
            gravity = Gravity.CENTER
        }
        page.addView(footer, LinearLayout.LayoutParams(-1, 36))
        setContentView(page)
    }

    private data class Tile(val icon: String, val title: String, val action: Action, val target: String)
    private enum class Action { APP, SETTINGS, CLEAN, PICK }

    private fun tileView(tile: Tile): TextView = TextView(this).apply {
        text = "${tile.icon}\n${tile.title}"
        textSize = 19f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        gravity = Gravity.CENTER
        setTextColor(cream)
        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.rgb(38, 46, 37), Color.rgb(25, 31, 26))
        ).apply {
            cornerRadius = 18f
            setStroke(2, olive)
        }
        isFocusable = true
        isFocusableInTouchMode = true
        setOnFocusChangeListener { v, focused ->
            v.background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                if (focused) intArrayOf(Color.rgb(75, 84, 48), Color.rgb(40, 48, 34))
                else intArrayOf(Color.rgb(38, 46, 37), Color.rgb(25, 31, 26))
            ).apply { cornerRadius = 18f; setStroke(if (focused) 4 else 2, if (focused) gold else olive) }
        }
        setOnClickListener { runAction(tile) }
    }

    private fun runAction(tile: Tile) {
        when (tile.action) {
            Action.SETTINGS -> startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
            Action.CLEAN -> startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_SETTINGS))
            Action.PICK -> showAppPicker()
            Action.APP -> launchByName(tile.target)
        }
    }

    private fun launchByName(name: String) {
        val matches = packageManager.getInstalledApplications(0).filter {
            packageManager.getApplicationLabel(it).toString().contains(name, ignoreCase = true)
        }
        val launchable = matches.firstNotNullOfOrNull { packageManager.getLaunchIntentForPackage(it.packageName) }
        if (launchable != null) startActivity(launchable)
        else Toast.makeText(this, "Приложение «$name» не найдено. Добавь его через «＋».", Toast.LENGTH_LONG).show()
    }

    private fun showAppPicker() {
        val apps = packageManager.getInstalledApplications(0)
            .mapNotNull { app ->
                packageManager.getLaunchIntentForPackage(app.packageName)?.let {
                    packageManager.getApplicationLabel(app).toString() to it
                }
            }.sortedBy { it.first.lowercase() }
        val labels = apps.map { it.first }.toTypedArray()
        android.app.AlertDialog.Builder(this)
            .setTitle("Выбери приложение")
            .setItems(labels) { _, which -> startActivity(apps[which].second) }
            .setNegativeButton("Закрыть", null)
            .show()
    }
}
