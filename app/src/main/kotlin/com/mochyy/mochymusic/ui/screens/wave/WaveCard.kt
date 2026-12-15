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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalConfiguration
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
    val heroMode = com.mochyy.mochymusic.ui.appearance.LocalGeneAppearance.current.homeHeroStyle
    if (heroMode == "NONE") return

    val module = viewModel.module()
    val spec = module?.waveSpec
    val playerConnection = LocalPlayerConnection.current
    val entries by viewModel.entries.collectAsState()
    val on = remember(entries, module) { module != null && spec != null && viewModel.isOn(module) }
    val scope = rememberCoroutineScope()
    var saved by rememberPreference(SettingsKey, defaultValue = "")
    val settings = remember(spec, saved) { (spec?.defaults ?: emptyMap()) + decodeWave(saved) }
    var sheet by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf<String?>(null) }
    // Yandex's 451: the VPN exits abroad and won't let us around it, so say what to change in the VPN
    val vpnBlocked = stringResource(R.string.wave_vpn_blocked)

    fun start() {
        val activeModule = module ?: return
        val activeSpec = spec ?: return
        val conn = playerConnection ?: return
        if (loading) return
        loading = true
        problem = null
        scope.launch {
            // a module asks its service with blocking calls: off the main thread, where Android forbids the network
            val first = runCatching { withContext(Dispatchers.IO) { activeModule.waveTracks(settings) } }
            loading = false
            first.onSuccess { hits ->
                if (hits.isEmpty()) {
                    problem = "Nothing came back from ${activeSpec.label}"
                } else {
                    conn.playQueue(WaveQueue(activeModule, settings, hits, activeSpec.label))
                }
            }.onFailure { problem = if (it.message?.contains("(451)") == true) vpnBlocked else it.message ?: "${activeSpec.label} didn't answer" }
        }
    }

    // light or dark with the app: the dots, the title and the play button take the page's ink
    val ink = MaterialTheme.colorScheme.onBackground
    val page = MaterialTheme.colorScheme.background
    val isCompactHero = heroMode == "COMPACT"
    val cloudHeight = when (heroMode) {
        "FULLSCREEN" -> (LocalConfiguration.current.screenHeightDp * 0.56f).coerceIn(340f, 520f).dp
        "COMPACT" -> 112.dp
        else -> 240.dp
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = topSpace,
                bottom = if (isCompactHero) 8.dp else if (on) 18.dp else 6.dp,
            ),
    ) {
        WaveCloud(
            ink = ink,
            modifier = Modifier
                .fillMaxWidth()
                .height(cloudHeight)
                .padding(horizontal = 24.dp),
        )
        if (on) {
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.padding(start = HomeContentInset - 4.dp, end = 20.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.wave_title),
                        fontSize = if (isCompactHero) 32.sp else 52.sp,
                        lineHeight = if (isCompactHero) 36.sp else 54.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = if (isCompactHero) (-0.8).sp else (-1.5).sp,
                        color = ink,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Spacer(Modifier.height(if (isCompactHero) 3.dp else 6.dp))
                    Text(
                        stringResource(R.string.wave_tagline),
                        fontSize = if (isCompactHero) 14.sp else 18.sp,
                        lineHeight = if (isCompactHero) 18.sp else 22.sp,
                        fontWeight = FontWeight.Medium,
                        color = ink.copy(alpha = 0.55f),
                    )
                }
                Spacer(Modifier.width(12.dp))
                // the wave's settings sit right above play, so the title keeps the whole width beside them
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (isCompactHero) 8.dp else 12.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(if (isCompactHero) 38.dp else 52.dp)
                            .clip(CircleShape)
                            .background(ink.copy(alpha = 0.11f))
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus) { sheet = true },
                    ) {
                        Icon(painterResource(R.drawable.tune), stringResource(R.string.wave_tune), tint = ink, modifier = Modifier.size(if (isCompactHero) 19.dp else 24.dp))
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(if (isCompactHero) 54.dp else 80.dp)
                            .clip(CircleShape)
                            .background(ink)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus) { start() },
                    ) {
                        if (loading) {
                            CircularProgressIndicator(color = page, strokeWidth = 3.dp, modifier = Modifier.size(if (isCompactHero) 22.dp else 30.dp))
                        } else {
                            Icon(painterResource(R.drawable.play), stringResource(R.string.wave_play), tint = page, modifier = Modifier.size(if (isCompactHero) 28.dp else 40.dp))
                        }
                    }
                }
            }
            problem?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, fontSize = 13.sp, color = Color(0xFFFF8A80), modifier = Modifier.padding(horizontal = HomeContentInset - 4.dp))
            }
        }
    }

    if (sheet && on && spec != null) {
        WaveSheet(
            spec = spec,
            settings = settings,
            onChange = { key, option -> saved = encodeWave(settings + (key to option)) },
            onDismiss = { sheet = false },
        )
    }
}

/**
 * A cloud of dots, like a halftone print: five soft blobs wander on their own loops, splitting off and running back
 * together, and every dot of the grid is as big as the cloud is thick there, with slow light and dark streaks through it.
 */
@Composable
private fun WaveCloud(ink: Color, modifier: Modifier = Modifier) {
    val time by rememberInfiniteTransition(label = "waveCloud").animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(durationMillis = 18_000, easing = LinearEasing), RepeatMode.Restart),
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
        val t = time

        // each blob: its centre (x in 0..1 across, y in 0..aspect down) on a loop whose speeds are whole numbers,
        // so the picture comes back round seamlessly, and its reach
        val bx = FloatArray(Blobs.size)
        val by = FloatArray(Blobs.size)
        Blobs.forEachIndexed { i, blob ->
            bx[i] = 0.5f + blob[0] * cos(blob[2] * t + blob[4])
            by[i] = aspect * (0.5f + blob[1] * sin(blob[3] * t + blob[5]))
        }

        for (row in 0 until rows) {
            val y = top + row * step
            val ny = y / size.width
            for (col in 0 until cols) {
                val x = left + col * step
                val nx = x / size.width
                var field = 0f
                for (i in Blobs.indices) {
                    val dx = nx - bx[i]
                    val dy = ny - by[i]
                    field += Blobs[i][6] / (dx * dx + dy * dy + 0.002f)
                }
                // 0 outside the cloud, 1 inside, a soft rim between; high enough that the blobs come apart
                val e = ((field - 1.1f) / 1.0f).coerceIn(0f, 1f)
                val thickness = e * e * (3 - 2 * e)
                if (thickness < 0.06f) continue
                val streak = 0.5f + 0.5f * sin(nx * 9f + ny * 5f + t * 2) * cos(ny * 7f - t)
                val shade = 0.45f + 0.55f * streak
                drawCircle(
                    color = ink.copy(alpha = (0.35f + 0.65f * shade) * thickness.coerceAtLeast(0.4f)),
                    radius = maxRadius * thickness * (0.75f + 0.25f * shade),
                    center = Offset(x, y),
                )
            }
        }
    }
}

// x reach, y reach, x speed, y speed, x phase, y phase, size
private val Blobs = arrayOf(
    floatArrayOf(0.28f, 0.24f, 1f, 2f, 0.0f, 0.3f, 0.020f),
    floatArrayOf(0.26f, 0.28f, 2f, 1f, 2.1f, 1.2f, 0.017f),
    floatArrayOf(0.32f, 0.20f, 1f, 3f, 4.0f, 2.0f, 0.014f),
    floatArrayOf(0.20f, 0.30f, 3f, 2f, 1.0f, 4.4f, 0.012f),
    floatArrayOf(0.12f, 0.14f, 2f, 3f, 3.3f, 0.8f, 0.011f),
)
