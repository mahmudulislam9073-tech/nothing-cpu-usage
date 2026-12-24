# Add a widget (3 steps)
1. Copy RamWidget.kt to a new file, e.g. UptimeWidget.kt, rename the class, and change `title` and `read()`.
   Return Reading(percent 0-100, "left label", "right label").
2. In Widgets.kt add UptimeWidget() to the list.
3. In AndroidManifest.xml copy one widget <receiver> block and change its name and label.

Code is in app/src/main/java/com/tecno/cpuwidget/
Commit the change and GitHub builds a new APK.
