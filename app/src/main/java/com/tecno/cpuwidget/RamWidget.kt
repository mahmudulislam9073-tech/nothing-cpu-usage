package com.tecno.cpuwidget

import android.app.ActivityManager
import android.content.Context

class RamWidget : DotWidget() {
    override val title = "RAM"
    override fun read(context: Context): Reading {
        val m = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(m)
        val used = m.totalMem - m.availMem
        return Reading((used * 100 / m.totalMem).toInt(), gb(used) + " used", gb(m.totalMem))
    }
}
