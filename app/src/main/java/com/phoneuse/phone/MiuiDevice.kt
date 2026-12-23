package com.phoneuse.phone

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings

/**
 * Detection and safe settings deep links for Xiaomi / POCO / Redmi devices running MIUI or HyperOS,
 * without root or ADB. On non-MIUI devices [isMiui] returns false and UI guidance stays quiet.
 */
object MiuiDevice {
    /** Pure JVM-testable check against manufacturer, brand, and optional MIUI version property. */
    fun isMiuiBuild(manufacturer: String?, brand: String?, miuiVersionProp: String?): Boolean {
        if (!miuiVersionProp.isNullOrBlank()) return true
        val m = manufacturer?.lowercase().orEmpty()
        val b = brand?.lowercase().orEmpty()
        return m == "xiaomi" || b in XIAOMI_BRANDS
    }

    fun isMiui(): Boolean = isMiuiBuild(Build.MANUFACTURER, Build.BRAND, readProp("ro.miui.ui.version.name"))

    /** Best-effort intents to open MIUI Autostart settings for this app. */
    fun autostartIntents(context: Context): List<Intent> = listOf(
        Intent("miui.intent.action.OP_AUTO_START").apply {
            addCategory(Intent.CATEGORY_DEFAULT)
        },
        Intent().apply {
            component = ComponentName(
                "com.miui.securitycenter",
                "com.miui.permcenter.autostart.AutoStartManagementActivity",
            )
        },
        Intent("miui.intent.action.APP_PERM_EDITOR").apply {
            setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity")
            putExtra("extra_pkgname", context.packageName)
        },
    )

    /** Best-effort intents to open MIUI Battery saver app policy ("No restrictions"). */
    fun batterySaverIntents(context: Context): List<Intent> = listOf(
        Intent().apply {
            component = ComponentName(
                "com.miui.powerkeeper",
                "com.miui.powerkeeper.ui.HiddenAppsConfigActivity",
            )
            putExtra("package_name", context.packageName)
            putExtra("package_label", context.applicationInfo.loadLabel(context.packageManager).toString())
        },
        Intent("miui.intent.action.POWER_HIDE_MODE_APP_LIST"),
        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
    )

    private fun readProp(name: String): String? = runCatching {
        val cls = Class.forName("android.os.SystemProperties")
        cls.getMethod("get", String::class.java).invoke(null, name) as? String
    }.getOrNull()?.takeIf { it.isNotBlank() }

    private val XIAOMI_BRANDS = setOf("xiaomi", "poco", "redmi")
}
