// WaveCard.kt
//
// Home's "Wave": a service's own endless radio made for the listener. The card starts it, the tune button
// opens the sheet of what kind of music it plays. Only there when an installed service has a wave.

package com.mochyy.mochymusic.ui.screens.wave

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.playback.queues.WaveQueue
import com.mochyy.mochymusic.ui.component.HomeContentInset
import com.mochyy.mochymusic.ui.component.RemoteFocus
import com.mochyy.mochymusic.utils.rememberPreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val SettingsKey = stringPreferencesKey("waveSettings")

internal fun decodeWave(saved: String): Map<String, String> =
    saved.split('&').mapNotNull { part -> part.split('=').takeIf { it.size == 2 && it[0].isNotBlank() }?.let { it[0] to it[1] } }.toMap()

internal fun encodeWave(settings: Map<String, String>): String = settings.entries.joinToString("&") { "${it.key}=${it.value}" }

@Composable
fun WaveCard(viewModel: WaveViewModel = hiltViewModel()) {
    val module = viewModel.module() ?: return
    val spec = module.waveSpec ?: return
    val playerConnection = LocalPlayerConnection.current ?: return
    val scope = rememberCoroutineScope()
    var saved by rememberPreference(SettingsKey, defaultValue = "")
    val settings = spec.defaults + decodeWave(saved)
    var sheet by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf<String?>(null) }

    fun start() {
        if (loading) return
        loading = true
        problem = null
        scope.launch {
            // a module asks its service with blocking calls: off the main thread, where Android forbids the network
            val first = runCatching { withContext(Dispatchers.IO) { module.waveTracks(settings) } }
            loading = false
            first.onSuccess { hits ->
                if (hits.isEmpty()) {
                    problem = "Nothing came back from ${spec.label}"
                } else {
                    playerConnection.playQueue(WaveQueue(module, settings, hits, spec.label))
                }
            }.onFailure { problem = it.message ?: "${spec.label} didn't answer" }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = HomeContentInset - 12.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF1A2236), Color(0xFF0D0F16))))
            .padding(horizontal = 24.dp, vertical = 22.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.wave_title), fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.wave_tagline), fontSize = 16.sp, color = Color.White.copy(alpha = 0.6f))
            }
            Spacer(Modifier.width(16.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF15161B))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus) { start() },
            ) {
                if (loading) {
                    androidx.compose.material3.CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
                } else {
                    Icon(painterResource(R.drawable.play), stringResource(R.string.wave_play), tint = Color.White, modifier = Modifier.size(34.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(width = 56.dp, height = 48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1C1C1E))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus) { sheet = true },
        ) {
            Icon(painterResource(R.drawable.tune), stringResource(R.string.wave_tune), tint = Color.White, modifier = Modifier.size(24.dp))
        }
        problem?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, fontSize = 13.sp, color = Color(0xFFFF8A80))
        }
    }

    if (sheet) {
        WaveSheet(
            spec = spec,
            settings = settings,
            onChange = { key, option -> saved = encodeWave(settings + (key to option)) },
            onDismiss = { sheet = false },
        )
    }
}
