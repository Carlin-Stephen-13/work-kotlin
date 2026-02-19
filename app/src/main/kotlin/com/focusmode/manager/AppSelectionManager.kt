package com.focusmode.manager

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable

/**
 * AppSelectionManager
 * Fetches all user-installed applications from the device.
 */
class AppSelectionManager(private val context: Context) {

    data class AppInfo(
        val packageName: String,
        val appName: String,
        val icon: Drawable?
    )

    fun getInstalledUserApps(): List<AppInfo> {
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)

        return apps
            .filter { app ->
                // Only user-installed apps (not system apps), excluding our own app
                (app.flags and ApplicationInfo.FLAG_SYSTEM) == 0 &&
                app.packageName != context.packageName
            }
            .mapNotNull { app ->
                try {
                    AppInfo(
                        packageName = app.packageName,
                        appName = pm.getApplicationLabel(app).toString(),
                        icon = pm.getApplicationIcon(app.packageName)
                    )
                } catch (e: PackageManager.NameNotFoundException) {
                    null
                }
            }
            .sortedBy { it.appName.lowercase() }
    }
}
