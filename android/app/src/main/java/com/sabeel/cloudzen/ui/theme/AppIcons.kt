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
        // the CloudZen mark: a cloud with a brain inside
        AppIcon("cloudzen", "CloudZen", "com.sabeel.cloudzen.IconCloudZen", Color(0xFF1B1D21), R.mipmap.ic_cloudzen_fg),
    )

    const val DEFAULT = "cloudzen"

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
