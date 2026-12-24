package com.tecno.cpuwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.widget.RemoteViews
import java.util.Locale
import kotlin.math.roundToInt

/** percent drives the big number and graph; left and right are the small labels. */
data class Reading(val percent: Int, val left: String, val right: String)

fun gb(bytes: Long) = String.format(Locale.US, "%.1f GB", bytes / 1073741824.0)

// 5x7 dot letters, so no font file is needed
private val glyphs = mapOf(
    'A' to "01110 10001 10001 11111 10001 10001 10001",
    'B' to "11110 10001 10001 11110 10001 10001 11110",
    'C' to "01110 10001 10000 10000 10000 10001 01110",
    'D' to "11110 10001 10001 10001 10001 10001 11110",
    'E' to "11111 10000 10000 11110 10000 10000 11111",
    'F' to "11111 10000 10000 11110 10000 10000 10000",
    'G' to "01110 10001 10000 10111 10001 10001 01111",
    'H' to "10001 10001 10001 11111 10001 10001 10001",
    'I' to "01110 00100 00100 00100 00100 00100 01110",
    'J' to "00111 00010 00010 00010 00010 10010 01100",
    'K' to "10001 10010 10100 11000 10100 10010 10001",
    'L' to "10000 10000 10000 10000 10000 10000 11111",
    'M' to "10001 11011 10101 10101 10001 10001 10001",
    'N' to "10001 10001 11001 10101 10011 10001 10001",
    'O' to "01110 10001 10001 10001 10001 10001 01110",
    'P' to "11110 10001 10001 11110 10000 10000 10000",
    'Q' to "01110 10001 10001 10001 10101 10010 01101",
    'R' to "11110 10001 10001 11110 10100 10010 10001",
    'S' to "01111 10000 10000 01110 00001 00001 11110",
    'T' to "11111 00100 00100 00100 00100 00100 00100",
    'U' to "10001 10001 10001 10001 10001 10001 01110",
    'V' to "10001 10001 10001 10001 10001 01010 00100",
    'W' to "10001 10001 10001 10101 10101 10101 01010",
    'X' to "10001 10001 01010 00100 01010 10001 10001",
    'Y' to "10001 10001 01010 00100 00100 00100 00100",
    'Z' to "11111 00001 00010 00100 01000 10000 11111",
    '0' to "01110 10001 10011 10101 11001 10001 01110",
    '1' to "00100 01100 00100 00100 00100 00100 01110",
    '2' to "01110 10001 00001 00010 00100 01000 11111",
    '3' to "11110 00001 00001 01110 00001 00001 11110",
    '4' to "00010 00110 01010 10010 11111 00010 00010",
    '5' to "11111 10000 11110 00001 00001 10001 01110",
    '6' to "00110 01000 10000 11110 10001 10001 01110",
    '7' to "11111 00001 00010 00100 01000 01000 01000",
    '8' to "01110 10001 10001 01110 10001 10001 01110",
    '9' to "01110 10001 10001 01111 00001 00010 01100",
    '%' to "11001 11010 00010 00100 01000 01011 10011"
)

/** Base class: shared drawing, history and updating for every widget. */
abstract class DotWidget : AppWidgetProvider() {
    abstract val title: String                 // up to 5 letters or digits
    abstract fun read(context: Context): Reading
    open val graph = true
    open val sampleSeconds = 5

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = refresh(context)

    fun refresh(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val name = ComponentName(context, javaClass)
        if (manager.getAppWidgetIds(name).isEmpty()) return

        val reading = read(context)
        val views = RemoteViews(context.packageName, R.layout.widget)
        views.setImageViewBitmap(R.id.image, draw(reading, history(context, reading.percent)))
        // tapping a widget restarts updates if the system stopped them
        views.setOnClickPendingIntent(R.id.image, PendingIntent.getForegroundService(
            context, 0, Intent(context, CpuService::class.java), PendingIntent.FLAG_IMMUTABLE))
        manager.updateAppWidget(name, views)
    }

    private fun history(context: Context, value: Int): List<Int> {
        val prefs = context.getSharedPreferences("history", Context.MODE_PRIVATE)
        var list = prefs.getString(title, "")!!.split(",").mapNotNull { it.toIntOrNull() }
        val now = System.currentTimeMillis()
        if (now - prefs.getLong(title + "_time", 0) >= sampleSeconds * 1000L - 500) {
            list = (list + value).takeLast(30)
            prefs.edit().putString(title, list.joinToString(",")).putLong(title + "_time", now).apply()
        }
        return list
    }

    private fun dots(c: Canvas, p: Paint, text: String, x: Float, y: Float) {
        text.forEachIndexed { n, ch ->
            glyphs[ch]?.split(" ")?.forEachIndexed { row, bits ->
                bits.forEachIndexed { col, b ->
                    if (b == '1') c.drawCircle(x + n * 30f + col * 5f + 2.5f, y + row * 5f + 2.5f, 2.7f, p)
                }
            }
        }
    }

    private fun draw(reading: Reading, history: List<Int>): Bitmap {
        val bitmap = Bitmap.createBitmap(664, 664, Bitmap.Config.ARGB_8888)
        val c = Canvas(bitmap)
        c.scale(1.5f, 1.5f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        p.color = Color.rgb(28, 28, 28)
        c.drawRoundRect(0f, 0f, 443f, 443f, 60f, 60f, p)

        p.color = Color.WHITE
        dots(c, p, title, 40f, 42f)
        val percent = "${reading.percent}%"
        dots(c, p, percent, 404f - (percent.length * 30f - 5f), 42f)

        p.textSize = 24f
        c.drawText(reading.left, 39f, 118f, p)
        p.textAlign = Paint.Align.RIGHT
        c.drawText(reading.right, 404f, 118f, p)

        val offset = 30 - history.size
        for (col in 0 until 30) {
            val value = if (graph) history.getOrNull(col - offset) ?: 0 else reading.percent
            val lit = (value * 18 / 100f).roundToInt().coerceAtLeast(1)
            for (row in 0 until 18) {
                p.color = if (row < lit) Color.WHITE else Color.rgb(62, 62, 62)
                c.drawCircle(45f + col * 12.24f, 394f - row * 12.24f, 5.6f, p)
            }
        }
        return bitmap
    }
}
