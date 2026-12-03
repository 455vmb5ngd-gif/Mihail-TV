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
    private val bg = Color.rgb(15, 19, 16)
    private val olive = Color.rgb(112, 126, 62)
    private val gold = Color.rgb(207, 177, 108)
    private val cream = Color.rgb(244, 240, 224)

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
            gravity = Gravity.CENTER
            setPadding(36, 18, 36, 18)
            setBackgroundColor(bg)
        }
        page.addView(TextView(this).apply {
            text = "МИХАИЛ ТВ"
            textSize = 17f
            letterSpacing = .12f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, 38))
        page.addView(TextView(this).apply {
            text = "КОЖЕВНИКОВ ТВ"
            textSize = 27f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setTextColor(cream)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, 52))
        page.addView(TextView(this).apply {
            text = "Выберите, что хотите посмотреть"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, 34))

        val grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        val tiles = listOf(
            Tile("▶", "ZONA", listOf("Zona", "ZONA")),
            Tile("▶", "VK ВИДЕО", listOf("VK Видео", "VK Video", "VK")),
            Tile("▦", "ПЛЕЙ МАРКЕТ", emptyList()),
            Tile("📺", "ОНЛАЙН ТВ", emptyList()),
            Tile("⚙", "НАСТРОЙКИ", emptyList())
        )
        for (r in 0..2) {
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            for (c in 0..1) {
                val index = r * 2 + c
                if (index < tiles.size) {
                    val tile = tiles[index]
                    val card = tileView(tile)
                    line.addView(card, LinearLayout.LayoutParams(0, 94, 1f).apply {
                        setMargins(10, 7, 10, 7)
                    })
                } else {
                    line.addView(View(this), LinearLayout.LayoutParams(0, 94, 1f))
                }
            }
            grid.addView(line, LinearLayout.LayoutParams(-1, 108))
        }
        page.addView(grid, LinearLayout.LayoutParams(-1, 324))
        page.addView(TextView(this).apply {
            text = "МИХАИЛ ТВ 1.0  •  PARFUM RAY"
            textSize = 11f
            setTextColor(olive)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, 30))
        setContentView(page)
        page.post { grid.getChildAt(0)?.let { (it as LinearLayout).getChildAt(0)?.requestFocus() } }
    }

    private data class Tile(
        val icon: String,
        val title: String,
        val names: List<String>
    )

    private fun tileView(tile: Tile): TextView = TextView(this).apply {
        text = "${tile.icon}\n${tile.title}"
        textSize = 19f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        gravity = Gravity.CENTER
        setTextColor(cream)
        isFocusable = true
        isFocusableInTouchMode = true
        background = tileBackground(false)
        setOnFocusChangeListener { v, focused ->
            v.background = tileBackground(focused)
            v.scaleX = if (focused) 1.025f else 1f
            v.scaleY = if (focused) 1.025f else 1f
        }
        setOnClickListener { runTile(tile) }
    }

    private fun tileBackground(focused: Boolean) = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        if (focused) intArrayOf(Color.rgb(78, 88, 49), Color.rgb(43, 53, 35))
        else intArrayOf(Color.rgb(37, 45, 36), Color.rgb(23, 29, 24))
    ).apply {
        cornerRadius = 20f
        setStroke(if (focused) 4 else 2, if (focused) gold else olive)
    }

    private fun runTile(tile: Tile) {
        if (tile.title == "НАСТРОЙКИ") {
            try { startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)) }
            catch (_: Exception) { Toast.makeText(this, "Не удалось открыть настройки", Toast.LENGTH_LONG).show() }
            return
        }
        if (tile.title == "ПЛЕЙ МАРКЕТ") {
            val playIntent = packageManager.getLaunchIntentForPackage("com.android.vending")
            if (playIntent != null) {
                try { startActivity(playIntent) }
                catch (_: Exception) { Toast.makeText(this, "Не удалось открыть Плей Маркет", Toast.LENGTH_LONG).show() }
            } else {
                Toast.makeText(this, "Плей Маркет не установлен на телевизоре", Toast.LENGTH_LONG).show()
            }
            return
        }
        if (tile.title == "ОНЛАЙН ТВ") {
            Toast.makeText(this, "Приложение онлайн-ТВ добавим после его установки", Toast.LENGTH_LONG).show()
            return
        }
        val candidates = packageManager.getInstalledApplications(0)
            .filter { app -> tile.names.any { name ->
                packageManager.getApplicationLabel(app).toString().contains(name, true)
            } }.map { it.packageName }
        val intent = candidates.distinct().firstNotNullOfOrNull {
            packageManager.getLaunchIntentForPackage(it)
        }
        if (intent != null) {
            try { startActivity(intent) }
            catch (_: Exception) { Toast.makeText(this, "Не удалось запустить ${tile.title}", Toast.LENGTH_LONG).show() }
        } else {
            Toast.makeText(this, "Приложение «${tile.title}» не найдено или недоступно", Toast.LENGTH_LONG).show()
        }
    }
}
