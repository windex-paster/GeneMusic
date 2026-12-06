package com.mochyy.mochymusic.ui.appearance

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders the custom background (solid / gradient / gallery image) + subtle background pattern + top aura.
 * Used both inside the live preview phone and behind the real app screens.
 */
@Composable
fun AppearanceBackgroundLayer(
    config: AppearanceConfig,
    dark: Boolean,
    accentSeed: Color = Color(0xFFFF6A3D),
    modifier: Modifier = Modifier,
) {
    val bg = AppearanceStore.resolvedBackground(config, dark)
    val accent = AppearanceStore.resolvedAccent(config, dark, accentSeed)
    val auraColor = if (config.auraColorArgb != 0) Color(config.auraColorArgb) else accent

    Box(modifier = modifier.fillMaxSize().background(bg)) {
        when (config.bgStyle) {
            "GRADIENT" -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    auraColor.copy(alpha = 0.42f),
                                    bg,
                                    bg,
                                )
                            )
                        )
                )
            }
            "IMAGE" -> {
                val file = remember(config.bgImagePath) {
                    config.bgImagePath.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
                }
                if (file != null) {
                    AsyncImage(
                        model = file,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (config.bgBlur > 0.02f) Modifier.blur((config.bgBlur * 28f).dp) else Modifier),
                    )
                    if (config.bgDim > 0.01f) {
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = config.bgDim.coerceIn(0f, 0.88f))))
                    }
                }
            }
        }

        // Top Aura ambient glow
        if (config.auraEnabled && config.auraIntensity > 0.02f) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            auraColor.copy(alpha = (0.48f * config.auraIntensity).coerceIn(0f, 0.65f)),
                            auraColor.copy(alpha = (0.16f * config.auraIntensity).coerceIn(0f, 0.25f)),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.08f),
                        radius = size.width * 0.95f,
                    )
                )
            }
        }

        // Subtle geometric background pattern
        if (config.patternKind != "NONE" && config.patternDensity > 0.02f) {
            val ink = AppearanceStore.resolvedText(config, dark).copy(alpha = 0.05f + 0.09f * config.patternDensity)
            Canvas(Modifier.fillMaxSize()) {
                val step = (44f - 24f * config.patternDensity).coerceIn(14f, 44f) * density
                when (config.patternKind) {
                    "DOTS" -> {
                        var y = step / 2f
                        while (y < size.height) {
                            var x = step / 2f
                            while (x < size.width) {
                                drawCircle(ink, radius = 1.6f * density, center = Offset(x, y))
                                x += step
                            }
                            y += step
                        }
                    }
                    "WAVES" -> {
                        var y = step
                        while (y < size.height) {
                            val path = Path()
                            var x = 0f
                            path.moveTo(0f, y)
                            while (x <= size.width) {
                                val wy = y + sin((x / size.width) * 4f * PI).toFloat() * (6f * density)
                                path.lineTo(x, wy)
                                x += 12f * density
                            }
                            drawPath(path, ink, style = Stroke(width = 1.1f * density))
                            y += step * 1.4f
                        }
                    }
                    "STROKES" -> {
                        var x = -size.height
                        while (x < size.width) {
                            drawLine(ink, Offset(x, 0f), Offset(x + size.height * 0.45f, size.height), strokeWidth = 1f * density)
                            x += step * 1.3f
                        }
                    }
                }
            }
        }
    }
}

/**
 * Non-interactive foreground atmosphere overlay (vignette, haze/fog, horizon glow, ambient particles).
 */
@Composable
fun AppearanceAtmosphereOverlay(
    config: AppearanceConfig,
    accent: Color = Color(0xFFFF6A3D),
    modifier: Modifier = Modifier,
) {
    val hasStatic = config.vignetteStrength > 0.02f || config.hazeStrength > 0.02f ||
        config.fogStrength > 0.02f || config.horizonGlow > 0.02f
    val hasParticles = config.particlesKind != "NONE" && config.particlesDensity > 0.02f
    if (!hasStatic && !hasParticles) return

    val phase = if (hasParticles) {
        val transition = rememberInfiniteTransition(label = "atmosphereParticles")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
            label = "particlePhase",
        )
        p
    } else 0f

    Canvas(modifier = modifier.fillMaxSize()) {
        // Haze (soft warm/cool wash)
        if (config.hazeStrength > 0.02f) {
            drawRect(accent.copy(alpha = (config.hazeStrength * 0.16f).coerceIn(0f, 0.22f)))
        }
        // Fog (mist from bottom)
        if (config.fogStrength > 0.02f) {
            drawRect(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = (config.fogStrength * 0.14f).coerceIn(0f, 0.18f)),
                        Color.White.copy(alpha = (config.fogStrength * 0.26f).coerceIn(0f, 0.30f)),
                    )
                )
            )
        }
        // Horizon glow along bottom edge
        if (config.horizonGlow > 0.02f) {
            drawRect(
                Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = (config.horizonGlow * 0.38f).coerceIn(0f, 0.45f)),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 1.02f),
                    radius = size.width * 0.85f,
                )
            )
        }
        // Vignette (darkened edges)
        if (config.vignetteStrength > 0.02f) {
            drawRect(
                Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = (config.vignetteStrength * 0.65f).coerceIn(0f, 0.72f)),
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = maxOf(size.width, size.height) * 0.72f,
                )
            )
        }
        // Ambient particles
        if (hasParticles) {
            val count = (8 + (config.particlesDensity * 34).toInt()).coerceIn(8, 42)
            for (i in 0 until count) {
                val seedX = ((i * 73 + 19) % 100) / 100f
                val seedY = ((i * 41 + 7) % 100) / 100f
                val speed = 0.6f + ((i * 29) % 10) * 0.08f
                when (config.particlesKind) {
                    "SNOW" -> {
                        val y = ((seedY + phase * speed) % 1f) * size.height
                        val x = (seedX + sin((phase * 2 * PI + i).toDouble()).toFloat() * 0.03f) * size.width
                        val r = (1.6f + (i % 3) * 0.9f) * density
                        drawCircle(Color.White.copy(alpha = 0.55f), radius = r, center = Offset(x, y))
                    }
                    "SPARKS" -> {
                        val y = (1f - ((seedY + phase * speed) % 1f)) * size.height
                        val x = (seedX + cos((phase * 2 * PI + i).toDouble()).toFloat() * 0.025f) * size.width
                        val r = (1.4f + (i % 3) * 0.7f) * density
                        drawCircle(accent.copy(alpha = 0.72f), radius = r, center = Offset(x, y))
                    }
                    "RAIN" -> {
                        val y = ((seedY + phase * speed * 1.8f) % 1f) * size.height
                        val x = seedX * size.width
                        drawLine(
                            Color.White.copy(alpha = 0.35f),
                            start = Offset(x, y),
                            end = Offset(x - 2f * density, y + 10f * density),
                            strokeWidth = 1.1f * density,
                        )
                    }
                    "STARS" -> {
                        val twinkle = 0.25f + 0.65f * (0.5f + 0.5f * sin((phase * 2 * PI * 2 + i * 1.3).toDouble()).toFloat())
                        val r = (1.2f + (i % 3) * 0.7f) * density
                        drawCircle(Color.White.copy(alpha = twinkle), radius = r, center = Offset(seedX * size.width, seedY * size.height))
                    }
                }
            }
        }
    }
}

/**
 * Decorative overlay on the edges of the player cover art ("Украшения").
 */
@Composable
fun CoverDecorationOverlay(
    decor: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    if (decor == "NONE") return
    val transition = rememberInfiniteTransition(label = "coverDecor")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Reverse),
        label = "decorPulse",
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val corners = listOf(
            Offset(size.width * 0.1f, size.height * 0.1f),
            Offset(size.width * 0.9f, size.height * 0.12f),
            Offset(size.width * 0.12f, size.height * 0.88f),
            Offset(size.width * 0.88f, size.height * 0.9f),
        )
        when (decor) {
            "SPARKLES" -> {
                corners.forEachIndexed { idx, c ->
                    val alpha = 0.55f + 0.4f * (if (idx % 2 == 0) pulse else 1f - pulse)
                    val arm = (7f + (idx % 2) * 3f) * density
                    drawLine(Color(0xFFFFE082).copy(alpha = alpha), Offset(c.x - arm, c.y), Offset(c.x + arm, c.y), 2f * density)
                    drawLine(Color(0xFFFFE082).copy(alpha = alpha), Offset(c.x, c.y - arm), Offset(c.x, c.y + arm), 2f * density)
                    drawCircle(Color.White.copy(alpha = alpha), 2.2f * density, c)
                }
            }
            "HEARTS" -> {
                val color = Color(0xFFFF5E7E).copy(alpha = 0.72f + 0.2f * pulse)
                corners.forEach { c ->
                    val r = 4.5f * density
                    drawCircle(color, r, Offset(c.x - r * 0.7f, c.y - r * 0.3f))
                    drawCircle(color, r, Offset(c.x + r * 0.7f, c.y - r * 0.3f))
                    val tri = Path().apply {
                        moveTo(c.x - r * 1.55f, c.y)
                        lineTo(c.x + r * 1.55f, c.y)
                        lineTo(c.x, c.y + r * 1.85f)
                        close()
                    }
                    drawPath(tri, color)
                }
            }
            "SNOW" -> {
                for (i in 0 until 10) {
                    val x = ((i * 37 + 11) % 90 + 5) / 100f * size.width
                    val y = if (i % 2 == 0) size.height * (0.06f + (i % 3) * 0.04f) else size.height * (0.94f - (i % 3) * 0.04f)
                    drawCircle(Color.White.copy(alpha = 0.65f + 0.25f * pulse), (2.2f + (i % 2)) * density, Offset(x, y))
                }
            }
            "NEON" -> {
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(accent, Color(0xFF4CC9F0), accent)),
                    style = Stroke(width = (3f + pulse * 1.5f) * density),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f * density, 28f * density),
                )
            }
        }
    }
}
