package com.tecno.cpuwidget

import android.content.Context

class CpuWidget : DotWidget() {
    override val title = "CPU"
    override fun read(context: Context) =
        Reading(Cpu.load(), "SD 778G+", "${Cpu.batteryTemp(context)}\u00B0 C")
}
