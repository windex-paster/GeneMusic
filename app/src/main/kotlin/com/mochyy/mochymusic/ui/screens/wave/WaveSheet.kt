// WaveSheet.kt
//
// What the wave plays, as a sheet: rows of tiles, one choice lit in each, taken from the service's own groups.

package com.mochyy.mochymusic.ui.screens.wave

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.module.WaveGroup
import com.mochyy.mochymusic.module.WaveOption
import com.mochyy.mochymusic.module.WaveSpec
import com.mochyy.mochymusic.ui.component.RemoteFocus

@Composable
private fun groupTitle(group: WaveGroup): String = when (group.key) {
    "diversity" -> stringResource(R.string.wave_group_diversity)
    "moodEnergy" -> stringResource(R.string.wave_group_mood)
    "language" -> stringResource(R.string.wave_group_language)
    else -> group.label
}

@Composable
private fun optionLabel(option: WaveOption): String = when (option.id) {
    "favorite" -> stringResource(R.string.wave_opt_favorite)
    "default" -> stringResource(R.string.wave_opt_default)
    "discover" -> stringResource(R.string.wave_opt_discover)
    "all" -> stringResource(R.string.wave_opt_all)
    "calm" -> stringResource(R.string.wave_opt_calm)
    "fun" -> stringResource(R.string.wave_opt_fun)
    "active" -> stringResource(R.string.wave_opt_active)
    "sad" -> stringResource(R.string.wave_opt_sad)
    "any" -> stringResource(R.string.wave_opt_any)
    // the languages are shown as the flags they mean
    "russian" -> "\uD83C\uDDF7\uD83C\uDDFA \uD83C\uDDFA\uD83C\uDDE6"
    "not-russian" -> "\uD83C\uDDEC\uD83C\uDDE7"
    else -> option.label
}

private fun optionIcon(option: WaveOption): Int? = when (option.id) {
    "favorite" -> R.drawable.favorite_border
    "default" -> R.drawable.shuffle
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WaveSheet(
    spec: WaveSpec,
    settings: Map<String, String>,
    onChange: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF0B0B0B),
        contentColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            spec.groups.forEach { group ->
                Text(groupTitle(group), fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.7f))
                Spacer(Modifier.height(12.dp))
                // three in a row for a short group, two for a long one
                val columns = if (group.options.size <= 3) group.options.size else 2
                group.options.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                        row.forEach { option ->
                            val on = settings[group.key] == option.id
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (columns == 2) 72.dp else 64.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(if (on) Color(0xFF2A2A2C) else Color(0xFF1C1C1E))
                                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus) { onChange(group.key, option.id) }
                                    .padding(horizontal = 12.dp),
                            ) {
                                optionIcon(option)?.let {
                                    Icon(painterResource(it), null, tint = if (on) Color.White else Color.White.copy(alpha = 0.5f), modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.size(8.dp))
                                }
                                Text(
                                    optionLabel(option),
                                    fontSize = 18.sp,
                                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                                    color = if (on) Color.White else Color.White.copy(alpha = 0.55f),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                )
                            }
                        }
                        // a short last row keeps its tiles the same width as the rest
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}
