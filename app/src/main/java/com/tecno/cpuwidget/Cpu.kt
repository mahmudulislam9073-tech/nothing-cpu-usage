package com.tecno.cpuwidget

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import java.io.File
import kotlin.math.roundToInt

object Cpu {
    /** Estimate from clock speeds. This is not true CPU usage. */
    fun load(): Int {
        val values = (0 until Runtime.getRuntime().availableProcessors()).mapNotNull { core ->
            val dir = "/sys/devices/system/cpu/cpu$core/cpufreq/"
            val cur = read(dir + "scaling_cur_freq") ?: return@mapNotNull null
            val min = read(dir + "cpuinfo_min_freq") ?: return@mapNotNull null
            val max = read(dir + "cpuinfo_max_freq") ?: return@mapNotNull null
            if (max > min) (cur - min) * 100f / (max - min) else null
        }
        return if (values.isEmpty()) 0 else values.average().roundToInt().coerceIn(0, 100)
    }

    private fun read(path: String): Float? =
        runCatching { File(path).readText().trim().toFloat() }.getOrNull()

    fun batteryTemp(context: Context): Int {
        val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        return ((i?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f).roundToInt()
    }
}
