package dev.focus.app

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import dev.focus.app.service.WindowReader
import dev.focus.core.ChosenApp

object InstalledApps {
    /** Apps that can be opened, except the ones that must always work. Slow: reads every name. */
    fun list(context: Context): List<ChosenApp> {
        val open = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val always = WindowReader.launchers(context) + WindowReader.interruptions(context) + WindowReader.SETTINGS + context.packageName
        return context.packageManager.queryIntentActivities(open, PackageManager.ResolveInfoFlags.of(0))
            .map { it.activityInfo.applicationInfo }
            .distinctBy { it.packageName }
            .filter { it.packageName !in always }
            .map { ChosenApp(it.packageName, it.loadLabel(context.packageManager).toString().trim().ifEmpty { it.packageName }) }
            .sortedBy { it.label.lowercase() }
    }
}
