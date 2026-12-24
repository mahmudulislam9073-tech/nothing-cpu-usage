package com.tecno.cpuwidget

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

class BatteryWidget : DotWidget() {
    override val title = "BAT"
    override val sampleSeconds = 600   // 30 columns = 5 hours
    override fun read(context: Context): Reading {
        val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
        val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val plugged = (i?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        return Reading(level * 100 / scale, if (plugged) "Charging" else "On battery",
            "${Cpu.batteryTemp(context)}\u00B0 C")
    }
}
