// the theme card at the top of settings: light, dark or the system's, one tile each

package com.mochyy.mochymusic.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.DarkModeKey
import com.mochyy.mochymusic.ui.component.RemoteFocus
import com.mochyy.mochymusic.ui.screens.DarkMode
import com.mochyy.mochymusic.ui.theme.InterFontFamily
import com.mochyy.mochymusic.utils.rememberEnumPreference

private val CardColor get() = com.mochyy.mochymusic.ui.theme.AppPalette.bubble
private val TileColor get() = com.mochyy.mochymusic.ui.theme.AppPalette.tile
private val IdleColor get() = com.mochyy.mochymusic.ui.theme.AppPalette.muted

/** [inGroup]: drawn as the first part of the card its neighbours share, with no card of its own */
@Composable
internal fun ThemeCard(inGroup: Boolean = false) {
    val (mode, setMode) = rememberEnumPreference(DarkModeKey, defaultValue = DarkMode.AUTO)
    val dark = when (mode) {
        DarkMode.ON -> true
        DarkMode.OFF -> false
        DarkMode.AUTO -> isSystemInDarkTheme()
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (inGroup) Modifier else Modifier.clip(RoundedCornerShape(24.dp)).background(CardColor))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(54.dp).clip(RoundedCornerShape(16.dp)).background(TileColor),
            ) {
                Icon(painterResource(if (dark) R.drawable.theme_moon else R.drawable.theme_sun), null, tint = com.mochyy.mochymusic.ui.theme.AppPalette.ink, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(stringResource(R.string.theme_card_title), fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = com.mochyy.mochymusic.ui.theme.AppPalette.ink)
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(if (dark) R.string.theme_card_night else R.string.theme_card_day),
                    fontFamily = InterFontFamily, fontSize = 15.sp, color = IdleColor,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ThemeTile(R.drawable.theme_sun, R.string.theme_card_light, mode == DarkMode.OFF, { setMode(DarkMode.OFF) }, Modifier.weight(1f))
            ThemeTile(R.drawable.theme_moon, R.string.theme_card_dark, mode == DarkMode.ON, { setMode(DarkMode.ON) }, Modifier.weight(1f))
            ThemeTile(R.drawable.theme_system, R.string.theme_card_system, mode == DarkMode.AUTO, { setMode(DarkMode.AUTO) }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ThemeTile(icon: Int, label: Int, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val content = if (selected) com.mochyy.mochymusic.ui.theme.AppPalette.page else IdleColor
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(84.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) com.mochyy.mochymusic.ui.theme.AppPalette.ink else TileColor)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus, onClick = onClick),
    ) {
        Icon(painterResource(icon), null, tint = content, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(8.dp))
        Text(stringResource(label), fontFamily = InterFontFamily, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, fontSize = 15.sp, color = content, maxLines = 1)
    }
}
