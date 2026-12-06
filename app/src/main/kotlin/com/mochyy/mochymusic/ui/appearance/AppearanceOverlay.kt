package com.mochyy.mochymusic.ui.appearance

import android.graphics.BitmapFactory
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

fun edgeShapeFor(appearance: GeneAppearance, radiusDp: Int = appearance.cornerRadiusDp): Shape {
    val r = radiusDp.coerceAtLeast(0)
    return when (appearance.edgeStyle) {
        "CHAMFERED" -> CutCornerShape(r.dp)
        "STEPPED" -> GenericShape { size, _ ->
            val s = (size.minDimension * 0.14f).coerceIn(4f, 18f)
            val s2 = s * 0.5f
            moveTo(s, 0f)
            lineTo(size.width - s, 0f)
            lineTo(size.width - s, s2)
            lineTo(size.width - s2, s2)
            lineTo(size.width - s2, s)
            lineTo(size.width, s)
            lineTo(size.width, size.height - s)
            lineTo(size.width - s2, size.height - s)
            lineTo(size.width - s2, size.height - s2)
            lineTo(size.width - s, size.height - s2)
            lineTo(size.width - s, size.height)
            lineTo(s, size.height)
            lineTo(s, size.height - s2)
            lineTo(s2, size.height - s2)
            lineTo(s2, size.height - s)
            lineTo(0f, size.height - s)
            lineTo(0f, s)
            lineTo(s2, s)
            lineTo(s2, s2)
            lineTo(s, s2)
            close()
        }
        "ROUND" -> RoundedCornerShape((r + 8).coerceAtMost(36).dp)
        "SMOOTH" -> RoundedCornerShape((r + 4).coerceAtMost(32).dp)
        else -> RoundedCornerShape(r.dp)
    }
}

fun maskShapeFor(maskKind: String, radiusDp: Int = 14): Shape = when (maskKind) {
    "CIRCLE" -> CircleShape
    "PILL" -> RoundedCornerShape(50)
    "DROP" -> RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomEndPercent = 50, bottomStartPercent = 12)
    "HEXAGON" -> GenericShape { size, _ ->
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rad = min(cx, cy)
        for (i in 0 until 6) {
            val a = (PI / 3.0 * i - PI / 2.0)
            val x = cx + (rad * cos(a)).toFloat()
            val y = cy + (rad * sin(a)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    "STAR" -> GenericShape { size, _ ->
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outer = min(cx, cy)
        val inner = outer * 0.56f
        for (i in 0 until 10) {
            val a = (PI / 5.0 * i - PI / 2.0)
            val r = if (i % 2 == 0) outer else inner
            val x = cx + (r * cos(a)).toFloat()
            val y = cy + (r * sin(a)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    "FLOWER" -> GenericShape { size, _ ->
        val cx = size.width / 2f
        val cy = size.height / 2f
        val base = min(cx, cy) * 0.78f
        val amp = min(cx, cy) * 0.21f
        val steps = 72
        for (i in 0..steps) {
            val a = (2.0 * PI * i / steps)
            val r = base + (amp * cos(6.0 * a)).toFloat()
            val x = cx + (r * cos(a)).toFloat()
            val y = cy + (r * sin(a)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    else -> RoundedCornerShape(radiusDp.coerceAtLeast(0).dp)
}

@Composable
fun rememberLoadedBitmap(path: String) = remember(path) {
    if (path.isBlank()) null
    else runCatching {
        val f = File(path)
        if (f.isFile) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
    }.getOrNull()
}

@Composable
fun AppearanceAtmosphereOverlay(
    appearance: GeneAppearance,
    accent: Color,
    isPlayer: Boolean = false,
    currentScreen: PreviewScreen = PreviewScreen.HOME,
    modifier: Modifier = Modifier,
) {
    val scopeAllowsEffects = appearance.isScopeEnabled(currentScreen)
    val layers = remember(appearance.decorLayersRaw) { appearance.decorLayers() }
    val bgBitmap = rememberLoadedBitmap(appearance.bgImagePath)

    val needsAnim = appearance.animationsEnabled && (
        (scopeAllowsEffects && appearance.particlesKind != "NONE") ||
            appearance.skyEffect != "NONE" ||
            layers.any { it.kind == "TORCHES" || it.kind == "GARLAND" || it.kind == "NEON" }
        )

    val phase = if (needsAnim) {
        val inf = rememberInfiniteTransition(label = "gene_atmosphere")
        val speedMs = (11000f / appearance.animationSpeed.coerceIn(0.4f, 2f)).toInt().coerceIn(3000, 20000)
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(speedMs, easing = LinearEasing), RepeatMode.Restart),
            label = "phase",
        )
        p
    } else 0.25f

    Box(modifier = modifier.fillMaxSize()) {
        // Optional user gallery background image
        if (appearance.bgStyle == "IMAGE" && bgBitmap != null && !isPlayer) {
            Image(
                bitmap = bgBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha((1f - appearance.bgDimAlpha).coerceIn(0.15f, 0.9f)),
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // 1. Background gradient if selected
            if (appearance.bgStyle == "GRADIENT" && !isPlayer) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            accent.copy(alpha = 0.24f),
                            Color.Transparent,
                            accent.copy(alpha = 0.14f),
                        ),
                    ),
                )
            }

            // 2. Aura top glow
            val auraColor = if (appearance.auraColorArgb != 0) Color(appearance.auraColorArgb) else accent
            if (appearance.auraStyle != "NONE" && appearance.auraIntensity > 0.02f) {
                val boost = when (appearance.auraStyle) {
                    "VIVID" -> 1.35f
                    "NEON" -> 1.55f
                    "DUAL" -> 1.15f
                    else -> 0.95f
                }
                val alpha = (appearance.auraIntensity * 0.36f * boost).coerceIn(0f, 0.72f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(auraColor.copy(alpha = alpha), Color.Transparent),
                        center = Offset(w * 0.5f, -h * 0.04f),
                        radius = w * 1.12f,
                    ),
                )
                if (appearance.auraStyle == "DUAL") {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF00E5FF).copy(alpha = alpha * 0.65f), Color.Transparent),
                            center = Offset(w * 0.85f, h * 0.18f),
                            radius = w * 0.8f,
                        ),
                    )
                }
            }

            // 3. Sky effect (Aurora / Stars / Storm / Water)
            if (appearance.skyEffect != "NONE") {
                drawSkyEffect(appearance.skyEffect, accent, phase)
            }

            // 4. Layout pattern (Вёрстка -> Узор)
            if (appearance.patternKind != "NONE") {
                drawLayoutPattern(
                    kind = appearance.patternKind,
                    density = appearance.patternDensity,
                    scale = appearance.patternSize,
                    color = accent,
                )
            }

            // 5. Procedural Texture (Текстуры)
            if (appearance.textureKind != "NONE" && appearance.textureVisibility > 0.01f) {
                drawTexturePattern(
                    kind = appearance.textureKind,
                    accent = accent,
                    visibility = appearance.textureVisibility,
                    scale = appearance.textureScale,
                    tint = appearance.textureTint,
                )
            }

            // 6. Light & Air: Tone, Rays, Fog, Haze, Vignette
            if (appearance.toneStrength > 0.01f) {
                drawRect(accent.copy(alpha = appearance.toneStrength * 0.22f))
            }
            if (appearance.raysStrength > 0.01f) {
                val rayA = appearance.raysStrength * 0.24f
                for (i in 0..3) {
                    val xStart = w * (0.08f + i * 0.24f)
                    val path = Path().apply {
                        moveTo(xStart, 0f)
                        lineTo(xStart + w * 0.14f, 0f)
                        lineTo(xStart - w * 0.12f, h * 0.78f)
                        lineTo(xStart - w * 0.26f, h * 0.78f)
                        close()
                    }
                    drawPath(
                        path = path,
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = rayA), Color.Transparent),
                            startY = 0f,
                            endY = h * 0.78f,
                        ),
                    )
                }
            }
            if (appearance.fogStrength > 0.01f) {
                val fogA = appearance.fogStrength * 0.34f
                val drift = sin(phase * 2f * PI.toFloat()) * w * 0.06f
                drawOval(
                    brush = Brush.radialGradient(listOf(Color.White.copy(alpha = fogA), Color.Transparent)),
                    topLeft = Offset(-w * 0.2f + drift, h * 0.62f),
                    size = Size(w * 1.4f, h * 0.45f),
                )
            }
            if (appearance.hazeStrength > 0.01f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, accent.copy(alpha = appearance.hazeStrength * 0.26f)),
                        startY = h * 0.35f,
                        endY = h,
                    ),
                )
            }

            // 7. Horizon Silhouette (NOT in player, per video 1392s)
            if (!isPlayer && appearance.horizonKind != "NONE") {
                val hColor = if (appearance.horizonColorArgb != 0) Color(appearance.horizonColorArgb) else Color(0xFF0A0D16)
                drawHorizon(
                    kind = appearance.horizonKind,
                    silhouetteColor = hColor,
                    accent = accent,
                    shimmer = appearance.horizonShimmer,
                    edge = appearance.horizonEdge,
                )
            }

            // 8. Vignette
            if (appearance.vignetteStrength > 0.01f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = appearance.vignetteStrength * 0.78f)),
                        center = Offset(w * 0.5f, h * 0.5f),
                        radius = maxOf(w, h) * 0.72f,
                    ),
                )
            }

            // 9. Multi-layer Edge Decorations (scoped)
            if (scopeAllowsEffects && layers.isNotEmpty()) {
                layers.forEach { layer ->
                    drawDecorLayer(layer, accent, phase)
                }
            }

            // 10. Animated Particles (scoped)
            if (scopeAllowsEffects && appearance.particlesKind != "NONE") {
                drawParticles(
                    kind = appearance.particlesKind,
                    phase = phase,
                    accent = accent,
                    gustStrength = appearance.particlesGustStrength,
                    gustFreq = appearance.particlesGustFreq,
                    direction = appearance.particlesDirection,
                )
            }
        }
    }
}

private fun DrawScope.drawSkyEffect(effect: String, accent: Color, phase: Float) {
    val w = size.width
    val h = size.height
    when (effect) {
        "AURORA" -> {
            val shift = sin(phase * 2f * PI.toFloat()) * w * 0.12f
            drawOval(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        Color(0xFF00E5A0).copy(alpha = 0.22f),
                        accent.copy(alpha = 0.26f),
                        Color(0xFF7C4DFF).copy(alpha = 0.20f),
                        Color.Transparent,
                    ),
                ),
                topLeft = Offset(-w * 0.15f + shift, h * 0.03f),
                size = Size(w * 1.3f, h * 0.26f),
            )
        }
        "STARS" -> {
            for (i in 0 until 40) {
                val sx = ((i * 73 + 17) % 100) / 100f * w
                val sy = ((i * 41 + 9) % 48) / 100f * h
                val twinkle = 0.25f + 0.65f * ((sin((phase * 2f * PI + i).toDouble()).toFloat() + 1f) * 0.5f)
                drawCircle(Color.White.copy(alpha = twinkle * 0.75f), radius = (1.2f + (i % 3) * 0.7f).dp.toPx(), center = Offset(sx, sy))
            }
        }
        "STORM" -> {
            val flash = if (phase > 0.88f && phase < 0.92f) 0.22f else 0f
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF1A2238).copy(alpha = 0.45f), Color.Transparent),
                    startY = 0f,
                    endY = h * 0.35f,
                ),
            )
            if (flash > 0f) drawRect(Color(0xFFCFE8FF).copy(alpha = flash))
        }
        "WATER" -> {
            val step = 34.dp.toPx()
            var y = step
            while (y < h * 0.45f) {
                val p = Path()
                var x = 0f
                while (x <= w) {
                    val wy = y + sin((x / 28f) + phase * 2f * PI.toFloat() + y * 0.02f) * 4.dp.toPx()
                    if (x == 0f) p.moveTo(x, wy) else p.lineTo(x, wy)
                    x += 16f
                }
                drawPath(p, Color(0xFF64D2FF).copy(alpha = 0.14f), style = Stroke(1.2.dp.toPx()))
                y += step
            }
        }
    }
}

private fun DrawScope.drawLayoutPattern(kind: String, density: Float, scale: Float, color: Color) {
    val w = size.width
    val h = size.height
    val step = (44f - density * 24f).coerceIn(16f, 48f).dp.toPx()
    val r = (3.5f + scale * 5f).dp.toPx()
    val c = color.copy(alpha = 0.13f)
    var y = step * 0.5f
    var row = 0
    while (y < h) {
        var x = if (row % 2 == 0) step * 0.5f else step
        while (x < w) {
            when (kind) {
                "DOTS" -> drawCircle(c, radius = r * 0.42f, center = Offset(x, y))
                "NOTES" -> {
                    drawCircle(c, radius = r * 0.45f, center = Offset(x, y))
                    drawLine(c, Offset(x + r * 0.4f, y), Offset(x + r * 0.4f, y - r * 1.4f), strokeWidth = 1.4.dp.toPx())
                    drawLine(c, Offset(x + r * 0.4f, y - r * 1.4f), Offset(x + r * 1.0f, y - r * 1.1f), strokeWidth = 1.6.dp.toPx())
                }
                "WAVES" -> {
                    drawArc(
                        color = c,
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(x - r, y - r * 0.5f),
                        size = Size(r * 2f, r * 1.4f),
                        style = Stroke(1.3.dp.toPx()),
                    )
                }
                "STROKES" -> {
                    drawLine(c, Offset(x - r * 0.6f, y + r * 0.6f), Offset(x + r * 0.6f, y - r * 0.6f), strokeWidth = 1.4.dp.toPx())
                }
                "STATUS", "BADGE" -> {
                    drawRoundRect(
                        color = c,
                        topLeft = Offset(x - r * 0.7f, y - r * 0.45f),
                        size = Size(r * 1.4f, r * 0.9f),
                        cornerRadius = CornerRadius(r * 0.4f, r * 0.4f),
                        style = Stroke(1.2.dp.toPx()),
                    )
                }
            }
            x += step
        }
        y += step
        row++
    }
}

fun DrawScope.drawTexturePattern(
    kind: String,
    accent: Color,
    visibility: Float,
    scale: Float = 1f,
    tint: Float = 0.3f,
) {
    val w = size.width
    val h = size.height
    val a = (visibility * 0.34f).coerceIn(0.02f, 0.55f)
    val base = if (tint > 0.05f) accent.copy(alpha = a) else Color.White.copy(alpha = a)
    val cell = (22f * scale.coerceIn(0.5f, 2.2f)).dp.toPx()

    when (kind) {
        "GRASS_TOP" -> {
            var y = 0f
            var row = 0
            while (y < h) {
                var x = 0f
                var col = 0
                while (x < w) {
                    val shade = ((row * 7 + col * 13) % 4)
                    val g = when (shade) {
                        0 -> Color(0xFF3E8E41)
                        1 -> Color(0xFF4CAF50)
                        2 -> Color(0xFF2E7D32)
                        else -> Color(0xFF66BB6A)
                    }
                    drawRect(g.copy(alpha = a * 0.85f), Offset(x, y), Size(cell, cell))
                    x += cell
                    col++
                }
                y += cell
                row++
            }
        }
        "GRASS_SIDE" -> {
            val topBand = min(h * 0.25f, cell * 1.5f)
            drawRect(Color(0xFF4CAF50).copy(alpha = a), Offset.Zero, Size(w, topBand))
            drawRect(Color(0xFF6D4C41).copy(alpha = a * 0.85f), Offset(0f, topBand), Size(w, h - topBand))
            var x = 0f
            var i = 0
            while (x < w) {
                val drop = ((i * 19) % 3 + 1) * (cell * 0.35f)
                drawRect(Color(0xFF388E3C).copy(alpha = a), Offset(x, topBand), Size(cell * 0.7f, drop))
                x += cell * 0.7f
                i++
            }
        }
        "DIRT" -> {
            var y = 0f; var r = 0
            while (y < h) {
                var x = 0f; var c = 0
                while (x < w) {
                    val k = (r * 11 + c * 5) % 4
                    val col = when (k) {
                        0 -> Color(0xFF5D4037)
                        1 -> Color(0xFF6D4C41)
                        2 -> Color(0xFF4E342E)
                        else -> Color(0xFF795548)
                    }
                    drawRect(col.copy(alpha = a * 0.85f), Offset(x, y), Size(cell, cell))
                    x += cell; c++
                }
                y += cell; r++
            }
        }
        "STONE", "COBBLE" -> {
            var y = 0f; var r = 0
            while (y < h) {
                var x = if (kind == "COBBLE" && r % 2 == 1) -cell * 0.5f else 0f
                var c = 0
                while (x < w) {
                    val shade = 0.45f + ((r * 13 + c * 7) % 4) * 0.1f
                    drawRect(Color(shade, shade, shade, a * 0.8f), Offset(x, y), Size(cell - 1.5f, cell - 1.5f))
                    if (kind == "COBBLE") {
                        drawRect(Color.Black.copy(alpha = a * 0.55f), Offset(x, y), Size(cell, cell), style = Stroke(1.4f))
                    }
                    x += cell; c++
                }
                y += cell; r++
            }
        }
        "PLANKS" -> {
            val plankH = cell * 0.85f
            var y = 0f; var r = 0
            while (y < h) {
                val c = if (r % 2 == 0) Color(0xFF8D6E63) else Color(0xFFA1887F)
                drawRect(c.copy(alpha = a * 0.75f), Offset(0f, y), Size(w, plankH - 1.5f))
                drawLine(Color.Black.copy(alpha = a * 0.55f), Offset(0f, y + plankH), Offset(w, y + plankH), strokeWidth = 1.4f)
                val seamX = ((r * 37 + 19) % 100) / 100f * w
                drawLine(Color.Black.copy(alpha = a * 0.45f), Offset(seamX, y), Offset(seamX, y + plankH), strokeWidth = 1.2f)
                y += plankH; r++
            }
        }
        "LEAVES" -> {
            var y = 0f; var r = 0
            while (y < h) {
                var x = 0f; var c = 0
                while (x < w) {
                    if ((r + c) % 2 == 0) {
                        drawCircle(Color(0xFF2E7D32).copy(alpha = a * 0.9f), radius = cell * 0.44f, center = Offset(x + cell * 0.5f, y + cell * 0.5f))
                    } else {
                        drawCircle(Color(0xFF43A047).copy(alpha = a * 0.65f), radius = cell * 0.34f, center = Offset(x + cell * 0.5f, y + cell * 0.5f))
                    }
                    x += cell; c++
                }
                y += cell; r++
            }
        }
        "ASANOHA" -> {
            val step = cell * 1.4f
            var y = 0f
            while (y < h + step) {
                var x = 0f
                while (x < w + step) {
                    val cx = x; val cy = y
                    for (k in 0 until 6) {
                        val ang = k * PI / 3.0
                        val ex = cx + (step * 0.5f * cos(ang)).toFloat()
                        val ey = cy + (step * 0.5f * sin(ang)).toFloat()
                        drawLine(base, Offset(cx, cy), Offset(ex, ey), strokeWidth = 1.1.dp.toPx())
                    }
                    x += step
                }
                y += step * 0.866f
            }
        }
        "WAVES" -> {
            val step = cell * 1.5f
            var y = 0f; var row = 0
            while (y < h + step) {
                var x = if (row % 2 == 0) 0f else -step * 0.5f
                while (x < w + step) {
                    for (ring in 1..3) {
                        val rr = step * 0.17f * ring
                        drawArc(
                            color = base,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(x - rr, y - rr),
                            size = Size(rr * 2f, rr * 2f),
                            style = Stroke(1.1.dp.toPx()),
                        )
                    }
                    x += step
                }
                y += step * 0.45f; row++
            }
        }
        "INK" -> {
            for (i in 0..7) {
                val cx = ((i * 53 + 13) % 100) / 100f * w
                val cy = ((i * 37 + 21) % 100) / 100f * h
                val rad = (45 + (i % 4) * 28).dp.toPx() * scale
                drawCircle(
                    brush = Brush.radialGradient(listOf(base.copy(alpha = a * 0.9f), Color.Transparent), center = Offset(cx, cy), radius = rad),
                    radius = rad,
                    center = Offset(cx, cy),
                )
            }
        }
        "AMETHYST" -> {
            val step = cell * 1.6f
            var y = 0f; var r = 0
            while (y < h + step) {
                var x = 0f; var c = 0
                while (x < w + step) {
                    val p = Path().apply {
                        moveTo(x + step * 0.5f, y)
                        lineTo(x + step, y + step * 0.5f)
                        lineTo(x + step * 0.5f, y + step)
                        lineTo(x, y + step * 0.5f)
                        close()
                    }
                    val col = if ((r + c) % 2 == 0) Color(0xFF9C27B0) else Color(0xFFCE93D8)
                    drawPath(p, col.copy(alpha = a * 0.55f))
                    drawPath(p, Color.White.copy(alpha = a * 0.45f), style = Stroke(1.dp.toPx()))
                    x += step; c++
                }
                y += step; r++
            }
        }
        "GRID" -> {
            var x = 0f
            while (x < w) {
                drawLine(base, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                x += cell
            }
            var y = 0f
            while (y < h) {
                drawLine(base, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                y += cell
            }
        }
        "NOISE" -> {
            val count = (260 * visibility).toInt().coerceIn(50, 320)
            for (i in 0 until count) {
                val x = ((i * 97 + 13) % 1000) / 1000f * w
                val y = ((i * 193 + 29) % 1000) / 1000f * h
                drawCircle(Color.White.copy(alpha = a * 0.55f), radius = 1.dp.toPx(), center = Offset(x, y))
            }
        }
    }
}

private fun DrawScope.drawHorizon(
    kind: String,
    silhouetteColor: Color,
    accent: Color,
    shimmer: Float,
    edge: String,
) {
    val w = size.width
    val h = size.height
    val baseH = h * 0.20f

    if (shimmer > 0.02f) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, accent.copy(alpha = shimmer * 0.34f)),
                startY = h - baseH * 1.8f,
                endY = h,
            ),
        )
    }

    val path = Path()
    when (kind) {
        "MOUNTAINS" -> {
            // Distant misty ridge
            val far = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h - baseH * 0.58f)
                lineTo(w * 0.24f, h - baseH * 1.18f)
                lineTo(w * 0.48f, h - baseH * 0.68f)
                lineTo(w * 0.74f, h - baseH * 1.28f)
                lineTo(w, h - baseH * 0.72f)
                lineTo(w, h)
                close()
            }
            drawPath(far, silhouetteColor.copy(alpha = 0.45f))
            path.apply {
                moveTo(0f, h)
                lineTo(0f, h - baseH * 0.45f)
                lineTo(w * 0.18f, h - baseH * 0.92f)
                lineTo(w * 0.36f, h - baseH * 0.52f)
                lineTo(w * 0.56f, h - baseH * 1.05f)
                lineTo(w * 0.78f, h - baseH * 0.62f)
                lineTo(w * 0.92f, h - baseH * 0.88f)
                lineTo(w, h - baseH * 0.5f)
                lineTo(w, h)
                close()
            }
        }
        "CITY" -> {
            val heights = floatArrayOf(0.45f, 0.82f, 0.58f, 1.04f, 0.66f, 0.94f, 0.48f, 0.88f, 0.62f, 0.76f, 0.52f)
            val bw = w / heights.size
            path.moveTo(0f, h)
            heights.forEachIndexed { i, hf ->
                val x0 = i * bw
                val topY = h - baseH * hf
                path.lineTo(x0, topY)
                path.lineTo(x0 + bw * 0.9f, topY)
                path.lineTo(x0 + bw * 0.9f, h - baseH * 0.22f)
            }
            path.lineTo(w, h)
            path.close()
            drawPath(path, silhouetteColor.copy(alpha = 0.86f))
            // Lit city windows
            heights.forEachIndexed { i, hf ->
                val x0 = i * bw + bw * 0.18f
                val topY = h - baseH * hf + 8.dp.toPx()
                for (row in 0..3) {
                    for (col in 0..1) {
                        if ((i + row + col) % 2 == 0) {
                            drawRect(
                                color = accent.copy(alpha = 0.55f),
                                topLeft = Offset(x0 + col * bw * 0.28f, topY + row * 10.dp.toPx()),
                                size = Size(bw * 0.14f, 4.dp.toPx()),
                            )
                        }
                    }
                }
            }
            if (edge == "GLOW") {
                drawPath(path, accent.copy(alpha = 0.55f), style = Stroke(1.8.dp.toPx()))
            }
            return
        }
        "PINE_FOREST" -> {
            path.moveTo(0f, h)
            val trees = 15
            val tw = w / trees
            for (i in 0 until trees) {
                val x = i * tw
                val peak = h - baseH * (0.45f + ((i * 37) % 5) * 0.14f)
                path.lineTo(x + tw * 0.25f, h - baseH * 0.35f)
                path.lineTo(x + tw * 0.5f, peak)
                path.lineTo(x + tw * 0.75f, h - baseH * 0.35f)
            }
            path.lineTo(w, h)
            path.close()
        }
        "REEF" -> {
            path.moveTo(0f, h)
            val cols = 10
            val cw = w / cols
            for (i in 0 until cols) {
                val cx = i * cw + cw * 0.5f
                val top = h - baseH * (0.38f + (i % 3) * 0.22f)
                path.quadraticTo(cx - cw * 0.2f, top, cx, top)
                path.quadraticTo(cx + cw * 0.3f, top + baseH * 0.25f, (i + 1) * cw, h - baseH * 0.25f)
            }
            path.lineTo(w, h)
            path.close()
        }
        else -> return
    }

    drawPath(path, silhouetteColor.copy(alpha = if (edge == "SOFT") 0.72f else 0.90f))
    if (edge == "GLOW") {
        drawPath(path, accent.copy(alpha = 0.65f), style = Stroke(2.dp.toPx()))
    } else if (edge == "SHARP") {
        drawPath(path, Color.White.copy(alpha = 0.20f), style = Stroke(1.dp.toPx()))
    }
}

private fun DrawScope.drawDecorLayer(layer: DecorLayer, accent: Color, phase: Float) {
    val w = size.width
    val h = size.height
    val count = (8 + (layer.density * 14f).toInt()).coerceIn(6, 24)
    val glowAlpha = if (layer.style == "GLOW") 0.95f else 0.72f

    when (layer.kind) {
        "ICICLES" -> {
            val step = w / count
            for (i in 0 until count) {
                val x = i * step
                val len = (18 + ((i * 29) % 34)).dp.toPx() * (0.6f + layer.density * 0.6f)
                val p = Path().apply {
                    moveTo(x, 0f)
                    lineTo(x + step * 0.85f, 0f)
                    lineTo(x + step * 0.42f, len)
                    close()
                }
                drawPath(
                    p,
                    Brush.verticalGradient(
                        listOf(Color(0xFFE1F5FE).copy(alpha = 0.78f), Color(0xFF81D4FA).copy(alpha = 0.30f)),
                        startY = 0f,
                        endY = len,
                    ),
                )
            }
        }
        "SNOW_CAPS" -> {
            val step = w / (count / 2).coerceAtLeast(5)
            var x = -step * 0.2f
            var i = 0
            while (x < w + step) {
                val r = step * (0.45f + (i % 3) * 0.1f)
                drawCircle(Color.White.copy(alpha = 0.86f), radius = r * 0.55f, center = Offset(x + r * 0.5f, r * 0.14f))
                x += step * 0.75f
                i++
            }
        }
        "VINES" -> {
            val strands = (count / 2).coerceIn(5, 12)
            for (i in 0 until strands) {
                val sx = w * (0.05f + i / strands.toFloat() * 0.9f)
                val len = (36 + (i * 23) % 58).dp.toPx()
                val p = Path().apply {
                    moveTo(sx, 0f)
                    cubicTo(sx - 12.dp.toPx(), len * 0.35f, sx + 14.dp.toPx(), len * 0.7f, sx + 4.dp.toPx(), len)
                }
                drawPath(p, Color(0xFF2E7D32).copy(alpha = 0.82f), style = Stroke(2.2.dp.toPx()))
                for (l in 1..3) {
                    val ly = len * (l / 3.5f)
                    val lx = sx + if (l % 2 == 0) 6.dp.toPx() else -6.dp.toPx()
                    drawOval(
                        color = Color(0xFF4CAF50).copy(alpha = 0.85f),
                        topLeft = Offset(lx - 5.dp.toPx(), ly - 3.dp.toPx()),
                        size = Size(10.dp.toPx(), 6.dp.toPx()),
                    )
                }
            }
        }
        "GARLAND" -> {
            val wireY = 14.dp.toPx()
            val wire = Path().apply {
                moveTo(0f, 4.dp.toPx())
                quadraticTo(w * 0.25f, wireY + 12.dp.toPx(), w * 0.5f, wireY)
                quadraticTo(w * 0.75f, wireY + 12.dp.toPx(), w, 4.dp.toPx())
            }
            drawPath(wire, Color.White.copy(alpha = 0.35f), style = Stroke(1.5.dp.toPx()))
            val bulbColors = listOf(Color(0xFFFFD54F), Color(0xFFFF5252), Color(0xFF69F0AE), Color(0xFF40C4FF), Color(0xFFE040FB))
            for (i in 1 until count) {
                val t = i.toFloat() / count
                val bx = t * w
                val sag = sin(t * PI.toFloat() * 2f).let { kotlin.math.abs(it) } * 12.dp.toPx()
                val by = 8.dp.toPx() + sag
                val col = bulbColors[i % bulbColors.size]
                val pulse = 0.65f + 0.35f * sin((phase * 2f * PI + i).toDouble()).toFloat()
                drawCircle(col.copy(alpha = 0.30f * pulse), radius = 11.dp.toPx(), center = Offset(bx, by))
                drawCircle(col.copy(alpha = glowAlpha * pulse), radius = 3.8.dp.toPx(), center = Offset(bx, by))
            }
        }
        "GRASS" -> {
            val yBase = if (layer.place == "TOP") 0f else h
            val dir = if (layer.place == "TOP") 1f else -1f
            val blades = count * 2
            val step = w / blades
            for (i in 0 until blades) {
                val x = i * step
                val bh = (14 + (i * 17) % 24).dp.toPx() * (0.6f + layer.density * 0.5f)
                val lean = ((i % 3) - 1) * 5.dp.toPx()
                val p = Path().apply {
                    moveTo(x, yBase)
                    quadraticTo(x + lean * 0.5f, yBase + dir * bh * 0.5f, x + lean, yBase + dir * bh)
                }
                drawPath(p, Color(0xFF43A047).copy(alpha = 0.78f), style = Stroke(2.2.dp.toPx()))
            }
        }
        "KELP" -> {
            val strands = (count / 2).coerceIn(5, 10)
            for (i in 0 until strands) {
                val x = w * (0.06f + i / strands.toFloat() * 0.88f)
                val kh = (55 + (i * 31) % 75).dp.toPx()
                val sway = sin((phase * 2f * PI + i).toDouble()).toFloat() * 10.dp.toPx()
                val p = Path().apply {
                    moveTo(x, h)
                    cubicTo(x - sway, h - kh * 0.33f, x + sway, h - kh * 0.66f, x + sway * 0.5f, h - kh)
                }
                drawPath(p, Color(0xFF00897B).copy(alpha = 0.65f), style = Stroke(4.dp.toPx()))
            }
        }
        "TORCHES" -> {
            val ys = listOf(h * 0.22f, h * 0.56f)
            val flicker = 0.85f + 0.15f * sin(phase * 8f * PI.toFloat())
            ys.forEach { ty ->
                listOf(10.dp.toPx(), w - 10.dp.toPx()).forEach { tx ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFFFF9800).copy(alpha = 0.42f * flicker), Color.Transparent),
                            center = Offset(tx, ty),
                            radius = 36.dp.toPx(),
                        ),
                        radius = 36.dp.toPx(),
                        center = Offset(tx, ty),
                    )
                    drawRect(Color(0xFF6D4C41), Offset(tx - 2.5.dp.toPx(), ty + 2.dp.toPx()), Size(5.dp.toPx(), 16.dp.toPx()))
                    drawCircle(Color(0xFFFFEB3B).copy(alpha = 0.95f), radius = 4.dp.toPx() * flicker, center = Offset(tx, ty))
                }
            }
        }
        "NEON" -> {
            val inset = 3.dp.toPx()
            val pulse = 0.72f + 0.28f * sin(phase * 2f * PI.toFloat())
            drawRoundRect(
                color = accent.copy(alpha = 0.35f * pulse),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2, h - inset * 2),
                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                style = Stroke(8.dp.toPx()),
            )
            drawRoundRect(
                color = accent.copy(alpha = 0.92f * pulse),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2, h - inset * 2),
                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                style = Stroke(2.2.dp.toPx()),
            )
        }
    }
}

private fun DrawScope.drawParticles(
    kind: String,
    phase: Float,
    accent: Color,
    gustStrength: Float,
    gustFreq: Float,
    direction: String,
) {
    val w = size.width
    val h = size.height
    val count = 28
    val dirSign = when (direction) {
        "LEFT" -> -1f
        "RIGHT" -> 1f
        else -> 0f
    }

    for (i in 0 until count) {
        val seedX = ((i * 73 + 19) % 100) / 100f
        val seedY = ((i * 41 + 7) % 100) / 100f
        val speed = 0.7f + (i % 5) * 0.22f
        val progress = (seedY + phase * speed) % 1f
        val y = if (kind == "SPARKS") (1f - progress) * h else progress * h
        val gustOffset = (
            dirSign * gustStrength * 90f * progress +
                sin((phase * 2f * PI * (1f + gustFreq * 2f) + i).toDouble()).toFloat() * (14f + gustStrength * 34f)
            )
        val x = ((seedX * w + gustOffset) % w + w) % w

        when (kind) {
            "SNOW" -> {
                val r = (1.6f + (i % 4) * 1.1f).dp.toPx()
                drawCircle(Color.White.copy(alpha = 0.72f), radius = r, center = Offset(x, y))
            }
            "LEAVES" -> {
                val leafCol = if (i % 2 == 0) Color(0xFFFF8F00) else Color(0xFFD84315)
                rotate(degrees = (progress * 360f + i * 33f) % 360f, pivot = Offset(x, y)) {
                    drawOval(leafCol.copy(alpha = 0.78f), Offset(x - 4.5.dp.toPx(), y - 2.5.dp.toPx()), Size(9.dp.toPx(), 5.dp.toPx()))
                }
            }
            "RAINDROPS" -> {
                drawLine(
                    color = Color(0xFF90CAF9).copy(alpha = 0.55f),
                    start = Offset(x, y),
                    end = Offset(x + dirSign * 6.dp.toPx(), y + 14.dp.toPx()),
                    strokeWidth = 1.3.dp.toPx(),
                )
            }
            "SPARKS" -> {
                val r = (1.4f + (i % 3) * 0.9f).dp.toPx()
                drawCircle(Color(0xFFFFAB40).copy(alpha = 0.45f), radius = r * 2.4f, center = Offset(x, y))
                drawCircle(Color(0xFFFFF59D).copy(alpha = 0.90f), radius = r, center = Offset(x, y))
            }
            "PETALS" -> {
                rotate(degrees = (progress * 260f + i * 45f) % 360f, pivot = Offset(x, y)) {
                    drawOval(Color(0xFFFFB7C5).copy(alpha = 0.80f), Offset(x - 4.dp.toPx(), y - 2.5.dp.toPx()), Size(8.dp.toPx(), 5.dp.toPx()))
                }
            }
            "STARS" -> {
                val twinkle = 0.35f + 0.65f * ((sin((phase * 4f * PI + i).toDouble()).toFloat() + 1f) * 0.5f)
                val r = (2f + (i % 3) * 1.2f).dp.toPx()
                drawLine(accent.copy(alpha = twinkle), Offset(x - r, y), Offset(x + r, y), strokeWidth = 1.4.dp.toPx())
                drawLine(accent.copy(alpha = twinkle), Offset(x, y - r), Offset(x, y + r), strokeWidth = 1.4.dp.toPx())
            }
        }
    }
}

@Composable
fun CoverDecorationOverlay(
    decor: String,
    accent: Color,
    frame: String = "NONE",
    frameWidthDp: Int = 3,
    radiusDp: Int = 18,
    modifier: Modifier = Modifier,
) {
    if (decor == "NONE" && frame == "NONE") return
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val r = radiusDp.dp.toPx()
        val fw = frameWidthDp.coerceIn(1, 12).dp.toPx()

        // 1. Cover Frame
        when (frame) {
            "THIN" -> drawRoundRect(Color.White.copy(alpha = 0.55f), cornerRadius = CornerRadius(r, r), style = Stroke(fw))
            "GLOW" -> {
                drawRoundRect(accent.copy(alpha = 0.40f), cornerRadius = CornerRadius(r, r), style = Stroke(fw * 2.4f))
                drawRoundRect(accent.copy(alpha = 0.92f), cornerRadius = CornerRadius(r, r), style = Stroke(fw))
            }
            "DOUBLE" -> {
                drawRoundRect(Color.White.copy(alpha = 0.75f), cornerRadius = CornerRadius(r, r), style = Stroke(fw * 0.7f))
                val ins = fw * 2f
                drawRoundRect(
                    Color.White.copy(alpha = 0.45f),
                    topLeft = Offset(ins, ins),
                    size = Size(w - ins * 2, h - ins * 2),
                    cornerRadius = CornerRadius((r - ins).coerceAtLeast(0f)),
                    style = Stroke(fw * 0.55f),
                )
            }
            "ASANOHA" -> {
                drawRoundRect(Color(0xFFFFD54F).copy(alpha = 0.85f), cornerRadius = CornerRadius(r, r), style = Stroke(fw + 2.dp.toPx()))
                drawRoundRect(Color(0xFF4E342E).copy(alpha = 0.7f), cornerRadius = CornerRadius(r, r), style = Stroke(1.2.dp.toPx()))
            }
            "WAVES" -> {
                drawRoundRect(Color(0xFF4FC3F7).copy(alpha = 0.85f), cornerRadius = CornerRadius(r, r), style = Stroke(fw + 2.dp.toPx()))
                drawRoundRect(Color(0xFF01579B).copy(alpha = 0.65f), cornerRadius = CornerRadius(r, r), style = Stroke(1.5.dp.toPx()))
            }
            "INK" -> {
                drawRoundRect(Color(0xFF1A1A1A).copy(alpha = 0.92f), cornerRadius = CornerRadius(r, r), style = Stroke(fw + 3.dp.toPx()))
                drawRoundRect(Color.White.copy(alpha = 0.25f), cornerRadius = CornerRadius(r, r), style = Stroke(1.dp.toPx()))
            }
            "AMETHYST" -> {
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFFCE93D8), Color(0xFF7B1FA2), Color(0xFFE040FB))),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(fw + 2.5.dp.toPx()),
                )
            }
            "SILVER" -> {
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFFECEFF1), Color(0xFF78909C), Color(0xFFFFFFFF))),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(fw + 2.dp.toPx()),
                )
            }
            "CUSTOM" -> {
                drawRoundRect(accent.copy(alpha = 0.88f), cornerRadius = CornerRadius(r, r), style = Stroke(fw + 2.dp.toPx()))
            }
        }

        // 2. Cover Decorations (all 15 from video 588s-600s)
        when (decor) {
            "FLUFF" -> {
                listOf(Offset(w * 0.14f, h * 0.14f), Offset(w * 0.86f, h * 0.2f), Offset(w * 0.8f, h * 0.84f)).forEach { c ->
                    drawCircle(Color.White.copy(alpha = 0.35f), 14.dp.toPx(), c)
                    drawCircle(Color.White.copy(alpha = 0.8f), 6.dp.toPx(), c)
                }
            }
            "CONFETTI" -> {
                val cols = listOf(Color(0xFFFF5252), Color(0xFFFFD740), Color(0xFF69F0AE), Color(0xFF40C4FF), Color(0xFFE040FB))
                for (i in 0 until 14) {
                    val x = if (i % 2 == 0) w * (0.06f + (i % 4) * 0.08f) else w * (0.68f + (i % 4) * 0.08f)
                    val y = h * (0.08f + (i * 19 % 84) / 100f)
                    rotate(i * 37f, Offset(x, y)) {
                        drawRect(cols[i % cols.size].copy(alpha = 0.88f), Offset(x - 4.dp.toPx(), y - 2.dp.toPx()), Size(8.dp.toPx(), 4.dp.toPx()))
                    }
                }
            }
            "HEARTS" -> {
                listOf(Offset(w * 0.14f, h * 0.14f), Offset(w * 0.85f, h * 0.16f), Offset(w * 0.84f, h * 0.84f)).forEach { c ->
                    drawCircle(Color(0xFFFF4081), 5.dp.toPx(), Offset(c.x - 3.dp.toPx(), c.y))
                    drawCircle(Color(0xFFFF4081), 5.dp.toPx(), Offset(c.x + 3.dp.toPx(), c.y))
                    val p = Path().apply {
                        moveTo(c.x - 7.5.dp.toPx(), c.y + 1.5.dp.toPx())
                        lineTo(c.x, c.y + 10.dp.toPx())
                        lineTo(c.x + 7.5.dp.toPx(), c.y + 1.5.dp.toPx())
                        close()
                    }
                    drawPath(p, Color(0xFFFF4081))
                }
            }
            "PUMPKIN" -> {
                val cx = w * 0.86f; val cy = h * 0.86f
                drawOval(Color(0xFFFF6D00), Offset(cx - 12.dp.toPx(), cy - 9.dp.toPx()), Size(24.dp.toPx(), 18.dp.toPx()))
                drawRect(Color(0xFF33691E), Offset(cx - 2.dp.toPx(), cy - 13.dp.toPx()), Size(4.dp.toPx(), 5.dp.toPx()))
                drawCircle(Color(0xFF1A1A1A), 2.dp.toPx(), Offset(cx - 4.dp.toPx(), cy - 2.dp.toPx()))
                drawCircle(Color(0xFF1A1A1A), 2.dp.toPx(), Offset(cx + 4.dp.toPx(), cy - 2.dp.toPx()))
            }
            "WEB" -> {
                val c = Color.White.copy(alpha = 0.65f)
                val ox = w; val oy = 0f
                val rad = w * 0.34f
                for (i in 0..4) {
                    val a = PI / 2.0 + (PI / 8.0) * i
                    drawLine(c, Offset(ox, oy), Offset(ox + (rad * cos(a)).toFloat(), oy + (rad * sin(a)).toFloat()), 1.2.dp.toPx())
                }
                for (ring in 1..3) {
                    val rr = rad * (ring / 3f)
                    drawArc(c, 90f, 90f, false, Offset(ox - rr, oy - rr), Size(rr * 2, rr * 2), style = Stroke(1.dp.toPx()))
                }
            }
            "VINES", "LEAVES" -> {
                val p = Path().apply {
                    moveTo(0f, h * 0.25f)
                    quadraticTo(w * 0.14f, h * 0.12f, w * 0.32f, 0f)
                }
                drawPath(p, Color(0xFF2E7D32), style = Stroke(3.dp.toPx()))
                drawOval(Color(0xFF66BB6A), Offset(w * 0.08f, h * 0.10f), Size(14.dp.toPx(), 8.dp.toPx()))
                drawOval(Color(0xFF43A047), Offset(w * 0.18f, h * 0.04f), Size(12.dp.toPx(), 7.dp.toPx()))
            }
            "MANGA" -> {
                val cx = w * 0.86f; val cy = h * 0.14f
                val c = Color(0xFFFF5252)
                drawLine(c, Offset(cx - 8.dp.toPx(), cy - 8.dp.toPx()), Offset(cx - 2.dp.toPx(), cy - 2.dp.toPx()), 2.4.dp.toPx())
                drawLine(c, Offset(cx + 8.dp.toPx(), cy - 8.dp.toPx()), Offset(cx + 2.dp.toPx(), cy - 2.dp.toPx()), 2.4.dp.toPx())
                drawLine(c, Offset(cx - 8.dp.toPx(), cy + 8.dp.toPx()), Offset(cx - 2.dp.toPx(), cy + 2.dp.toPx()), 2.4.dp.toPx())
                drawLine(c, Offset(cx + 8.dp.toPx(), cy + 8.dp.toPx()), Offset(cx + 2.dp.toPx(), cy + 2.dp.toPx()), 2.4.dp.toPx())
            }
            "INKBLOT" -> {
                val cx = w * 0.14f; val cy = h * 0.86f
                drawCircle(Color(0xFF111114), 10.dp.toPx(), Offset(cx, cy))
                drawCircle(Color(0xFF111114), 4.dp.toPx(), Offset(cx + 12.dp.toPx(), cy - 6.dp.toPx()))
                drawCircle(Color(0xFF111114), 3.dp.toPx(), Offset(cx - 8.dp.toPx(), cy - 11.dp.toPx()))
            }
            "MOON" -> {
                val cx = w * 0.85f; val cy = h * 0.15f
                drawCircle(Color(0xFFFFF59D), 11.dp.toPx(), Offset(cx, cy))
                drawCircle(Color(0xFF10131C), 9.dp.toPx(), Offset(cx + 4.dp.toPx(), cy - 2.dp.toPx()))
            }
            "CRYSTALS" -> {
                val p = Path().apply {
                    moveTo(w * 0.85f, h * 0.72f)
                    lineTo(w * 0.92f, h * 0.85f)
                    lineTo(w * 0.85f, h * 0.96f)
                    lineTo(w * 0.78f, h * 0.85f)
                    close()
                }
                drawPath(p, Color(0xFF80DEEA).copy(alpha = 0.85f))
                drawPath(p, Color.White.copy(alpha = 0.75f), style = Stroke(1.2.dp.toPx()))
            }
            "GLARE" -> {
                drawLine(
                    brush = Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.45f), Color.Transparent)),
                    start = Offset(0f, h * 0.25f),
                    end = Offset(w * 0.45f, 0f),
                    strokeWidth = 18.dp.toPx(),
                )
            }
            "MUSHROOM" -> {
                val cx = w * 0.15f; val cy = h * 0.88f
                drawRect(Color(0xFFF5EFE6), Offset(cx - 3.dp.toPx(), cy - 2.dp.toPx()), Size(6.dp.toPx(), 10.dp.toPx()))
                drawArc(Color(0xFFE53935), 180f, 180f, true, Offset(cx - 10.dp.toPx(), cy - 10.dp.toPx()), Size(20.dp.toPx(), 16.dp.toPx()))
                drawCircle(Color.White, 2.dp.toPx(), Offset(cx - 4.dp.toPx(), cy - 5.dp.toPx()))
                drawCircle(Color.White, 2.dp.toPx(), Offset(cx + 4.dp.toPx(), cy - 6.dp.toPx()))
            }
            "LANTERN" -> {
                val cx = w * 0.86f
                drawLine(Color(0xFFB0BEC5), Offset(cx, 0f), Offset(cx, h * 0.14f), 2.dp.toPx())
                drawCircle(Color(0xFFFFB300).copy(alpha = 0.35f), 16.dp.toPx(), Offset(cx, h * 0.18f))
                drawRoundRect(Color(0xFFFFD54F), Offset(cx - 6.dp.toPx(), h * 0.13f), Size(12.dp.toPx(), 14.dp.toPx()), CornerRadius(3.dp.toPx()))
            }
            "PIXEL_TORCH", "PIXEL_FIRE" -> {
                val cx = w * 0.86f; val cy = h * 0.86f
                val px = 4.dp.toPx()
                if (decor == "PIXEL_TORCH") {
                    drawRect(Color(0xFF795548), Offset(cx - px * 0.5f, cy), Size(px, px * 2.5f))
                }
                drawRect(Color(0xFFFF5722), Offset(cx - px, cy - px), Size(px * 2, px))
                drawRect(Color(0xFFFFC107), Offset(cx - px * 0.6f, cy - px * 1.8f), Size(px * 1.2f, px))
                drawRect(Color(0xFFFFF59D), Offset(cx - px * 0.3f, cy - px * 2.4f), Size(px * 0.6f, px * 0.8f))
            }
            "STARS", "SPARKLES" -> {
                listOf(Offset(w * 0.12f, h * 0.14f), Offset(w * 0.88f, h * 0.16f), Offset(w * 0.86f, h * 0.84f)).forEach { p ->
                    val s = 7.dp.toPx()
                    drawLine(Color(0xFFFFF176), Offset(p.x - s, p.y), Offset(p.x + s, p.y), 2.dp.toPx())
                    drawLine(Color(0xFFFFF176), Offset(p.x, p.y - s), Offset(p.x, p.y + s), 2.dp.toPx())
                }
            }
            "SNOW" -> {
                for (i in 0..8) {
                    val x = w * (0.06f + i * 0.11f)
                    drawCircle(Color.White.copy(alpha = 0.85f), (6 + i % 3 * 2).dp.toPx(), Offset(x, 2.dp.toPx()))
                }
            }
        }
    }
}
