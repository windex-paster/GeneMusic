// WaveCard.kt
//
// Home's "Wave": a service's own endless radio made for the listener, at the top of home. A slowly moving
// halftone cloud over a big title; the round white button starts it, the tune button beside it opens the sheet
// of what kind of music it plays. Only there when an installed service has a wave.

package com.mochyy.mochymusic.ui.screens.wave

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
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
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val SettingsKey = stringPreferencesKey("waveSettings")

internal fun decodeWave(saved: String): Map<String, String> =
    saved.split('&').mapNotNull { part -> part.split('=').takeIf { it.size == 2 && it[0].isNotBlank() }?.let { it[0] to it[1] } }.toMap()

internal fun encodeWave(settings: Map<String, String>): String = settings.entries.joinToString("&") { "${it.key}=${it.value}" }

/**
 * The wave at the top of home. [topSpace] keeps it clear of the status bar and home's own header when it's the
 * first thing on the page.
 */
@Composable
fun WaveCard(topSpace: Dp = 0.dp, viewModel: WaveViewModel = hiltViewModel()) {
    val module = viewModel.module() ?: return
    val spec = module.waveSpec ?: return
    val playerConnection = LocalPlayerConnection.current ?: return
    // play and the wave's settings only while the service itself is switched on in the modules
    val entries by viewModel.entries.collectAsState()
    val on = remember(entries, module) { viewModel.isOn(module) }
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
            .padding(top = topSpace, bottom = 18.dp),
    ) {
        WaveCloud(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(horizontal = 24.dp),
        )
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = HomeContentInset - 4.dp, end = 20.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.wave_title),
                    fontSize = 52.sp,
                    lineHeight = 54.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1.5).sp,
                    color = Color.White,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (on) stringResource(R.string.wave_tagline) else stringResource(R.string.wave_module_off, module.info.name),
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.55f),
                )
            }
            if (on) Spacer(Modifier.width(12.dp))
            if (on) Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // what the wave plays: a quiet round button just left of play
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1C1C1E))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus) { sheet = true },
                ) {
                    Icon(painterResource(R.drawable.tune), stringResource(R.string.wave_tune), tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus) { start() },
                ) {
                    if (loading) {
                        CircularProgressIndicator(color = Color.Black, strokeWidth = 3.dp, modifier = Modifier.size(30.dp))
                    } else {
                        Icon(painterResource(R.drawable.play), stringResource(R.string.wave_play), tint = Color.Black, modifier = Modifier.size(40.dp))
                    }
                }
            }
        }
        problem?.takeIf { on }?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, fontSize = 13.sp, color = Color(0xFFFF8A80), modifier = Modifier.padding(horizontal = HomeContentInset - 4.dp))
        }
    }

    if (sheet && on) {
        WaveSheet(
            spec = spec,
            settings = settings,
            onChange = { key, option -> saved = encodeWave(settings + (key to option)) },
            onDismiss = { sheet = false },
        )
    }
}

/**
 * A cloud of white dots, like a halftone print: three soft blobs drift around each other and every dot of the
 * grid is as big as the cloud is thick there, with slow light and dark streaks running through it.
 */
@Composable
private fun WaveCloud(modifier: Modifier = Modifier) {
    val time by rememberInfiniteTransition(label = "waveCloud").animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(durationMillis = 24_000, easing = LinearEasing), RepeatMode.Restart),
        label = "waveCloudTime",
    )
    Canvas(modifier) {
        val step = 6.dp.toPx()
        val maxRadius = step * 0.46f
        val cols = (size.width / step).toInt()
        val rows = (size.height / step).toInt()
        if (cols <= 0 || rows <= 0) return@Canvas
        val left = (size.width - (cols - 1) * step) / 2f
        val top = (size.height - (rows - 1) * step) / 2f
        val aspect = size.height / size.width

        // the blobs' centres (x in 0..1 across, y in 0..aspect down) and reach, each on its own slow loop
        val t = time
        val ax = 0.33f + 0.10f * cos(t);            val ay = aspect * (0.42f + 0.08f * sin(t * 2))
        val bx = 0.68f + 0.09f * sin(t + 1.3f);     val by = aspect * (0.50f + 0.10f * cos(t + 0.7f))
        val cx = 0.50f + 0.18f * cos(t * 2 + 2.1f); val cy = aspect * (0.40f + 0.12f * sin(t + 2.6f))
        val ar = 0.050f; val br = 0.044f; val cr = 0.030f

        for (row in 0 until rows) {
            val y = top + row * step
            val ny = y / size.width
            for (col in 0 until cols) {
                val x = left + col * step
                val nx = x / size.width
                val field = ar / ((nx - ax) * (nx - ax) + (ny - ay) * (ny - ay) + 0.004f) +
                    br / ((nx - bx) * (nx - bx) + (ny - by) * (ny - by) + 0.004f) +
                    cr / ((nx - cx) * (nx - cx) + (ny - cy) * (ny - cy) + 0.004f)
                // 0 outside the cloud, 1 inside, a soft rim between
                val e = ((field - 0.9f) / 1.1f).coerceIn(0f, 1f)
                val thickness = e * e * (3 - 2 * e)
                if (thickness < 0.06f) continue
                val streak = 0.5f + 0.5f * sin(nx * 9f + ny * 5f + t * 2) * cos(ny * 7f - t)
                val shade = 0.45f + 0.55f * streak
                drawCircle(
                    color = Color.White.copy(alpha = (0.35f + 0.65f * shade) * thickness.coerceAtLeast(0.4f)),
                    radius = maxRadius * thickness * (0.75f + 0.25f * shade),
                    center = Offset(x, y),
                )
            }
        }
    }
}
