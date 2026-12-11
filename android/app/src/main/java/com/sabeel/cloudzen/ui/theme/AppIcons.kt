package com.sabeel.cloudzen.ui.theme

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.ui.graphics.Color
import com.sabeel.cloudzen.R

class AppIcon(val id: String, val label: String, val component: String, val bg: Color, val fgRes: Int)

/** The app's icon set: each one is a separate activity-alias in the manifest. */
object AppIcons {
    val all = listOf(
        // CloudZen: the cloud over a zen line, on graphite, paper and teal
        AppIcon("cloudzen_dark", "CloudZen", "com.sabeel.cloudzen.IconCloudZenDark", Color(0xFF0E0F13), R.drawable.ic_fg_cloudzen),
        AppIcon("cloudzen_light", "CloudZen · light", "com.sabeel.cloudzen.IconCloudZenLight", Color(0xFFF4F5F7), R.drawable.ic_fg_cloudzen_ink),
        AppIcon("cloudzen_teal", "CloudZen · teal", "com.sabeel.cloudzen.IconCloudZenTeal", Color(0xFF2B8A96), R.drawable.ic_fg_cloudzen),
    )

    const val DEFAULT = "cloudzen_dark"

    /** Enables the chosen alias and disables the rest; the app doesn't restart. */
    fun apply(ctx: Context, id: String) {
        val pm = ctx.packageManager
        // Enable the new one first, then disable the old ones: otherwise for a moment there's no entry point at all.
        all.sortedByDescending { it.id == id }.forEach { icon ->
            val state = if (icon.id == id) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            pm.setComponentEnabledSetting(ComponentName(ctx, icon.component), state, PackageManager.DONT_KILL_APP)
        }
    }
}
