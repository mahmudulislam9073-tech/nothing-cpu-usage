package com.tecno.cpuwidget

// Every widget in the app. Add new ones to this list.
val widgets: List<DotWidget> by lazy {
    listOf(CpuWidget(), RamWidget(), BatteryWidget(), StorageWidget())
}
