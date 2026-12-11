package com.sabeel.cloudzen.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.sabeel.cloudzen.Graph
import com.sabeel.cloudzen.ui.Nav
import com.sabeel.cloudzen.ui.components.IconBtn
import com.sabeel.cloudzen.ui.components.OcSwitch
import com.sabeel.cloudzen.ui.components.SectionLabel
import com.sabeel.cloudzen.ui.components.SettingsGroup
import com.sabeel.cloudzen.ui.components.SettingsRow
import com.sabeel.cloudzen.ui.components.TopBar
import com.sabeel.cloudzen.ui.theme.Ic
import com.sabeel.cloudzen.ui.theme.screenBackdrop

/** Settings → Appearance → Winter: the whole winter look on or off, and each part of it on its own. */
@Composable
fun WinterScreen(nav: Nav) {
    val prefs = Graph.prefs
    Column(Modifier.fillMaxSize().screenBackdrop("WinterScreen")) {
        TopBar("Winter", left = { IconBtn(Ic.Back, { nav.pop() }) }, serif = true)
        Column(Modifier.weight(1f).verticalScroll(com.sabeel.cloudzen.ui.components.rememberKeptScroll("WinterScreen")).navigationBarsPadding().padding(bottom = 32.dp)) {
            SettingsGroup {
                SettingsRow("Winter look", subtitle = "From 1 December to 15 January", icon = Ic.Sparkle, trailing = { OcSwitch(prefs.winter) { prefs.winter = it } })
            }
            Spacer(Modifier.height(8.dp))
            Column(Modifier.alpha(if (prefs.winter) 1f else 0.4f)) {
                SectionLabel("What stays")
                SettingsGroup {
                    Part("Winter icons", "Snowflakes, fir trees and a jingle bell in place of the usual icons", prefs.winterIcons) { prefs.winterIcons = it }
                    Part("Snow on the input", "A thin layer of snow along the top of the text field", prefs.winterBarSnow) { prefs.winterBarSnow = it }
                    Part("Frost while it works", "A line of frost runs round the input while the agent works", prefs.winterFrost) { prefs.winterFrost = it }
                    Part("Falling snow", "Snow falls on the home screen", prefs.winterSnowfall) { prefs.winterSnowfall = it }
                    Part("New Year countdown", "Days, hours, minutes and seconds to 1 January, then a day of fireworks", prefs.winterCountdown) { prefs.winterCountdown = it }
                    Part("Snowflake by the model", "The chosen model is marked with a turning snowflake", prefs.winterFlake) { prefs.winterFlake = it }
                }
            }
        }
    }
}

@Composable
private fun Part(title: String, subtitle: String, on: Boolean, set: (Boolean) -> Unit) {
    val enabled = Graph.prefs.winter
    SettingsRow(title, subtitle = subtitle, trailing = { OcSwitch(on) { if (enabled) set(it) } }, onClick = if (enabled) ({ set(!on) }) else null)
}
