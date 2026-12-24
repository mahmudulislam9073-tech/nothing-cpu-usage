package com.tecno.cpuwidget

import android.content.Context
import android.os.Environment
import android.os.StatFs

class StorageWidget : DotWidget() {
    override val title = "DISK"
    override val graph = false   // shows a fill level instead of history
    override fun read(context: Context): Reading {
        val s = StatFs(Environment.getDataDirectory().path)
        val used = s.totalBytes - s.availableBytes
        return Reading((used * 100 / s.totalBytes).toInt(), gb(s.availableBytes) + " free", gb(s.totalBytes))
    }
}
