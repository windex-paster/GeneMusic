package com.mochyy.mochymusic.ui.appearance

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun DrawScope.stroke(widthFactor: Float = 0.082f) = Stroke(
    width = (size.minDimension * widthFactor).coerceAtLeast(1.5.dp.toPx()),
    cap = StrokeCap.Round,
    join = StrokeJoin.Round,
)

@Composable
fun EditorCloseIcon(tint: Color, size: Dp = 22.dp) {
    Canvas(Modifier.size(size)) {
        val p = this.size.minDimension * 0.22f
        val s = this.size.minDimension - p
        val sw = stroke(0.085f).width
        drawLine(tint, Offset(p, p), Offset(s, s), sw, StrokeCap.Round)
        drawLine(tint, Offset(s, p), Offset(p, s), sw, StrokeCap.Round)
    }
}

@Composable
fun EditorChevronRightIcon(tint: Color, size: Dp = 18.dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.36f, h * 0.22f)
            lineTo(w * 0.66f, h * 0.50f)
            lineTo(w * 0.36f, h * 0.78f)
        }
        drawPath(path, tint, style = stroke(0.095f))
    }
}

@Composable
fun EditorAllGridIcon(tint: Color, size: Dp = 17.dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val box = w * 0.34f
        val r = CornerRadius(w * 0.09f)
        val st = stroke(0.095f)
        val o1 = w * 0.10f; val o2 = w * 0.56f
        drawRoundRect(tint, Offset(o1, o1), Size(box, box), r, style = st)
        drawRoundRect(tint, Offset(o2, o1), Size(box, box), r, style = st)
        drawRoundRect(tint, Offset(o1, o2), Size(box, box), r, style = st)
        drawRoundRect(tint, Offset(o2, o2), Size(box, box), r, style = st)
    }
}

@Composable
fun EditorUndoIcon(tint: Color, size: Dp = 21.dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val st = stroke(0.088f)
        val arrow = Path().apply {
            moveTo(w * 0.36f, h * 0.24f)
            lineTo(w * 0.16f, h * 0.42f)
            lineTo(w * 0.36f, h * 0.60f)
        }
        drawPath(arrow, tint, style = st)
        val curve = Path().apply {
            moveTo(w * 0.19f, h * 0.42f)
            lineTo(w * 0.58f, h * 0.42f)
            cubicTo(w * 0.84f, h * 0.42f, w * 0.84f, h * 0.78f, w * 0.56f, h * 0.78f)
            lineTo(w * 0.46f, h * 0.78f)
        }
        drawPath(curve, tint, style = st)
    }
}

@Composable
fun EditorRedoIcon(tint: Color, size: Dp = 21.dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val st = stroke(0.088f)
        val arrow = Path().apply {
            moveTo(w * 0.64f, h * 0.24f)
            lineTo(w * 0.84f, h * 0.42f)
            lineTo(w * 0.64f, h * 0.60f)
        }
        drawPath(arrow, tint, style = st)
        val curve = Path().apply {
            moveTo(w * 0.81f, h * 0.42f)
            lineTo(w * 0.42f, h * 0.42f)
            cubicTo(w * 0.16f, h * 0.42f, w * 0.16f, h * 0.78f, w * 0.44f, h * 0.78f)
            lineTo(w * 0.54f, h * 0.78f)
        }
        drawPath(curve, tint, style = st)
    }
}

@Composable
fun EditorContrastIcon(tint: Color, size: Dp = 21.dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val r = w * 0.38f
        val c = Offset(w * 0.5f, h * 0.5f)
        drawCircle(tint, radius = r, center = c, style = stroke(0.088f))
        drawArc(
            color = tint,
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(c.x - r, c.y - r),
            size = Size(r * 2f, r * 2f),
        )
    }
}

@Composable
fun EditorResetIcon(tint: Color, size: Dp = 21.dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val r = w * 0.36f
        val st = stroke(0.088f)
        drawArc(
            color = tint,
            startAngle = -140f,
            sweepAngle = 295f,
            useCenter = false,
            topLeft = Offset(w * 0.5f - r, h * 0.5f - r),
            size = Size(r * 2f, r * 2f),
            style = st,
        )
        val arrow = Path().apply {
            moveTo(w * 0.20f, h * 0.22f)
            lineTo(w * 0.20f, h * 0.41f)
            lineTo(w * 0.39f, h * 0.41f)
        }
        drawPath(arrow, tint, style = st)
    }
}

// =========================================================================
// RIGHT RAIL ICONS (8 screens, pixel-matched to part1/Screenshot 23-14-33)
// =========================================================================

@Composable
fun PreviewScreenVectorIcon(screen: PreviewScreen, tint: Color, size: Dp = 21.dp) {
    when (screen) {
        PreviewScreen.HOME -> IconHome(tint, size)
        PreviewScreen.SEARCH -> IconSearch(tint, size)
        PreviewScreen.LIBRARY -> IconLibrary(tint, size)
        PreviewScreen.LIKED -> IconHeart(tint, size)
        PreviewScreen.PROFILE -> IconPerson(tint, size)
        PreviewScreen.PLAYER -> IconPlayCircle(tint, size)
        PreviewScreen.LYRICS -> IconMic(tint, size)
        PreviewScreen.SHOWCASE -> IconToggleSwitch(tint, size)
    }
}

// =========================================================================
// ALL 30 CATEGORY ICONS (pixel-matched to part1 screenshots 2–5 & f_122)
// =========================================================================

@Composable
fun CategoryVectorIcon(category: AppearanceCategory, tint: Color, size: Dp = 22.dp) {
    when (category) {
        AppearanceCategory.QUICK -> IconBolt(tint, size)
        AppearanceCategory.COLOR -> IconDroplet(tint, size)
        AppearanceCategory.FONT -> Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            Text("Aa", color = tint, fontSize = (size.value * 0.68f).sp, fontWeight = FontWeight.Medium)
        }
        AppearanceCategory.BACKGROUND -> IconPhoto(tint, size)
        AppearanceCategory.AURA -> IconAuraDots(tint, size)
        AppearanceCategory.SHAPE -> IconCornerArc(tint, size)
        AppearanceCategory.SIZES -> IconDiagonalArrows(tint, size)

        AppearanceCategory.HOME -> IconHome(tint, size)
        AppearanceCategory.LIBRARY -> IconLibrary(tint, size)
        AppearanceCategory.MINI_PLAYER -> IconMiniPlayer(tint, size)
        AppearanceCategory.PLAYER -> IconPlayCircle(tint, size)
        AppearanceCategory.LYRICS -> IconMic(tint, size)
        AppearanceCategory.NAV -> IconNavCapsule(tint, size)
        AppearanceCategory.DESKTOP -> IconDesktopWidgets(tint, size)

        AppearanceCategory.MATERIAL -> IconLayers(tint, size)
        AppearanceCategory.ICONS -> IconShapesGrid(tint, size)
        AppearanceCategory.COMPONENTS -> IconToggleSwitch(tint, size)
        AppearanceCategory.MOTION -> IconMotionCurve(tint, size)
        AppearanceCategory.LAYOUT -> IconLayoutGrid(tint, size)

        AppearanceCategory.TEXTURES -> IconPalette(tint, size)
        AppearanceCategory.VOLUME -> IconShield(tint, size)
        AppearanceCategory.PRESS -> IconSparkle4(tint, size)
        AppearanceCategory.DECOR -> IconStar5(tint, size)
        AppearanceCategory.PARTICLES -> IconCloud(tint, size)
        AppearanceCategory.AIR -> IconSunrise(tint, size)
        AppearanceCategory.HORIZON -> IconCrescentMoon(tint, size)
        AppearanceCategory.TRANSITIONS -> IconFlipTriangles(tint, size)
        AppearanceCategory.HEADERS -> IconPerson(tint, size)
        AppearanceCategory.SCOPE -> IconGlobe(tint, size)
        AppearanceCategory.THEMES -> IconBookmark(tint, size)
    }
}

@Composable
private fun IconBolt(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val p = Path().apply {
        moveTo(w * 0.56f, h * 0.12f)
        lineTo(w * 0.24f, h * 0.54f)
        lineTo(w * 0.50f, h * 0.54f)
        lineTo(w * 0.44f, h * 0.88f)
        lineTo(w * 0.76f, h * 0.46f)
        lineTo(w * 0.50f, h * 0.46f)
        close()
    }
    drawPath(p, tint, style = stroke())
}

@Composable
private fun IconDroplet(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val p = Path().apply {
        moveTo(w * 0.50f, h * 0.14f)
        cubicTo(w * 0.74f, h * 0.46f, w * 0.80f, h * 0.62f, w * 0.76f, h * 0.72f)
        cubicTo(w * 0.70f, h * 0.88f, w * 0.30f, h * 0.88f, w * 0.24f, h * 0.72f)
        cubicTo(w * 0.20f, h * 0.62f, w * 0.26f, h * 0.46f, w * 0.50f, h * 0.14f)
        close()
    }
    drawPath(p, tint, style = stroke())
}

@Composable
private fun IconPhoto(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawRoundRect(tint, Offset(w * 0.14f, h * 0.18f), Size(w * 0.72f, h * 0.64f), CornerRadius(w * 0.12f), style = st)
    drawCircle(tint, w * 0.06f, Offset(w * 0.34f, h * 0.38f))
    val m = Path().apply {
        moveTo(w * 0.18f, h * 0.72f)
        lineTo(w * 0.42f, h * 0.50f)
        lineTo(w * 0.58f, h * 0.64f)
        lineTo(w * 0.70f, h * 0.52f)
        lineTo(w * 0.84f, h * 0.72f)
    }
    drawPath(m, tint, style = st)
}

@Composable
private fun IconAuraDots(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val cx = this.size.width * 0.5f; val cy = this.size.height * 0.5f
    val rBig = this.size.minDimension * 0.075f
    val rMid = this.size.minDimension * 0.055f
    val rSm = this.size.minDimension * 0.042f
    drawCircle(tint, rBig, Offset(cx, cy))
    for (i in 0 until 6) {
        val a = i * PI / 3.0
        drawCircle(tint, rMid, Offset(cx + (this.size.width * 0.22f * cos(a)).toFloat(), cy + (this.size.height * 0.22f * sin(a)).toFloat()))
    }
    for (i in 0 until 4) {
        val a = i * PI / 2.0
        drawCircle(tint, rSm, Offset(cx + (this.size.width * 0.38f * cos(a)).toFloat(), cy + (this.size.height * 0.38f * sin(a)).toFloat()))
    }
}

@Composable
private fun IconCornerArc(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val p = Path().apply {
        moveTo(w * 0.26f, h * 0.80f)
        lineTo(w * 0.26f, h * 0.44f)
        quadraticTo(w * 0.26f, h * 0.24f, w * 0.46f, h * 0.24f)
        lineTo(w * 0.80f, h * 0.24f)
    }
    drawPath(p, tint, style = stroke(0.092f))
}

@Composable
private fun IconDiagonalArrows(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawLine(tint, Offset(w * 0.22f, h * 0.78f), Offset(w * 0.78f, h * 0.22f), st.width, StrokeCap.Round)
    val tr = Path().apply {
        moveTo(w * 0.54f, h * 0.22f)
        lineTo(w * 0.78f, h * 0.22f)
        lineTo(w * 0.78f, h * 0.46f)
    }
    val bl = Path().apply {
        moveTo(w * 0.46f, h * 0.78f)
        lineTo(w * 0.22f, h * 0.78f)
        lineTo(w * 0.22f, h * 0.54f)
    }
    drawPath(tr, tint, style = st)
    drawPath(bl, tint, style = st)
}

@Composable
private fun IconHome(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    val body = Path().apply {
        moveTo(w * 0.16f, h * 0.46f)
        lineTo(w * 0.50f, h * 0.17f)
        lineTo(w * 0.84f, h * 0.46f)
        lineTo(w * 0.84f, h * 0.82f)
        lineTo(w * 0.16f, h * 0.82f)
        close()
    }
    drawPath(body, tint, style = st)
    val door = Path().apply {
        moveTo(w * 0.40f, h * 0.82f)
        lineTo(w * 0.40f, h * 0.58f)
        lineTo(w * 0.60f, h * 0.58f)
        lineTo(w * 0.60f, h * 0.82f)
    }
    drawPath(door, tint, style = st)
}

@Composable
private fun IconSearch(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawCircle(tint, w * 0.28f, Offset(w * 0.44f, h * 0.44f), style = st)
    drawLine(tint, Offset(w * 0.65f, h * 0.65f), Offset(w * 0.84f, h * 0.84f), st.width, StrokeCap.Round)
}

@Composable
private fun IconLibrary(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val sw = stroke(0.088f).width
    drawLine(tint, Offset(w * 0.20f, h * 0.20f), Offset(w * 0.20f, h * 0.80f), sw, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.37f, h * 0.24f), Offset(w * 0.37f, h * 0.80f), sw, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.54f, h * 0.20f), Offset(w * 0.54f, h * 0.80f), sw, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.67f, h * 0.23f), Offset(w * 0.83f, h * 0.79f), sw, StrokeCap.Round)
}

@Composable
private fun IconHeart(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val p = Path().apply {
        moveTo(w * 0.50f, h * 0.82f)
        cubicTo(w * 0.16f, h * 0.60f, w * 0.14f, h * 0.30f, w * 0.32f, h * 0.22f)
        cubicTo(w * 0.42f, h * 0.18f, w * 0.48f, h * 0.26f, w * 0.50f, h * 0.32f)
        cubicTo(w * 0.52f, h * 0.26f, w * 0.58f, h * 0.18f, w * 0.68f, h * 0.22f)
        cubicTo(w * 0.86f, h * 0.30f, w * 0.84f, h * 0.60f, w * 0.50f, h * 0.82f)
        close()
    }
    drawPath(p, tint, style = stroke())
}

@Composable
private fun IconPerson(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawCircle(tint, w * 0.16f, Offset(w * 0.50f, h * 0.32f), style = st)
    val shoulders = Path().apply {
        moveTo(w * 0.22f, h * 0.82f)
        cubicTo(w * 0.22f, h * 0.58f, w * 0.78f, h * 0.58f, w * 0.78f, h * 0.82f)
    }
    drawPath(shoulders, tint, style = st)
}

@Composable
private fun IconMiniPlayer(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawRoundRect(tint, Offset(w * 0.26f, h * 0.14f), Size(w * 0.48f, h * 0.72f), CornerRadius(w * 0.10f), style = st)
    drawLine(tint, Offset(w * 0.42f, h * 0.72f), Offset(w * 0.58f, h * 0.72f), st.width, StrokeCap.Round)
}

@Composable
private fun IconPlayCircle(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawCircle(tint, w * 0.38f, Offset(w * 0.5f, h * 0.5f), style = st)
    val tri = Path().apply {
        moveTo(w * 0.42f, h * 0.35f)
        lineTo(w * 0.66f, h * 0.50f)
        lineTo(w * 0.42f, h * 0.65f)
        close()
    }
    drawPath(tri, tint)
}

@Composable
private fun IconMic(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawRoundRect(tint, Offset(w * 0.36f, h * 0.14f), Size(w * 0.28f, h * 0.44f), CornerRadius(w * 0.14f), style = st)
    drawArc(
        color = tint,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.24f, h * 0.30f),
        size = Size(w * 0.52f, h * 0.40f),
        style = st,
    )
    drawLine(tint, Offset(w * 0.50f, h * 0.70f), Offset(w * 0.50f, h * 0.86f), st.width, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.36f, h * 0.86f), Offset(w * 0.64f, h * 0.86f), st.width, StrokeCap.Round)
}

@Composable
private fun IconNavCapsule(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawLine(tint, Offset(w * 0.30f, h * 0.24f), Offset(w * 0.70f, h * 0.24f), st.width, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.24f, h * 0.40f), Offset(w * 0.76f, h * 0.40f), st.width, StrokeCap.Round)
    drawRoundRect(tint, Offset(w * 0.16f, h * 0.54f), Size(w * 0.68f, h * 0.28f), CornerRadius(h * 0.14f), style = st)
    val dotR = w * 0.04f
    drawCircle(tint, dotR, Offset(w * 0.36f, h * 0.68f))
    drawCircle(tint, dotR, Offset(w * 0.50f, h * 0.68f))
    drawCircle(tint, dotR, Offset(w * 0.64f, h * 0.68f))
}

@Composable
private fun IconDesktopWidgets(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawRoundRect(tint, Offset(w * 0.16f, h * 0.18f), Size(w * 0.68f, h * 0.30f), CornerRadius(w * 0.08f), style = st)
    drawRoundRect(tint, Offset(w * 0.16f, h * 0.58f), Size(w * 0.28f, h * 0.24f), CornerRadius(w * 0.07f), style = st)
    drawRoundRect(tint, Offset(w * 0.56f, h * 0.58f), Size(w * 0.28f, h * 0.24f), CornerRadius(w * 0.07f), style = st)
}

@Composable
private fun IconLayers(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    val top = Path().apply {
        moveTo(w * 0.50f, h * 0.16f)
        lineTo(w * 0.84f, h * 0.36f)
        lineTo(w * 0.50f, h * 0.56f)
        lineTo(w * 0.16f, h * 0.36f)
        close()
    }
    drawPath(top, tint, style = st)
    val mid = Path().apply {
        moveTo(w * 0.16f, h * 0.52f)
        lineTo(w * 0.50f, h * 0.72f)
        lineTo(w * 0.84f, h * 0.52f)
    }
    val bot = Path().apply {
        moveTo(w * 0.16f, h * 0.68f)
        lineTo(w * 0.50f, h * 0.86f)
        lineTo(w * 0.84f, h * 0.68f)
    }
    drawPath(mid, tint, style = st)
    drawPath(bot, tint, style = st)
}

@Composable
private fun IconShapesGrid(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawCircle(tint, w * 0.14f, Offset(w * 0.30f, h * 0.30f), style = st)
    drawRoundRect(tint, Offset(w * 0.56f, h * 0.16f), Size(w * 0.28f, h * 0.28f), CornerRadius(w * 0.05f), style = st)
    val tri = Path().apply {
        moveTo(w * 0.30f, h * 0.56f)
        lineTo(w * 0.45f, h * 0.84f)
        lineTo(w * 0.15f, h * 0.84f)
        close()
    }
    drawPath(tri, tint, style = st)
    drawLine(tint, Offset(w * 0.70f, h * 0.56f), Offset(w * 0.70f, h * 0.84f), st.width, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.56f, h * 0.70f), Offset(w * 0.84f, h * 0.70f), st.width, StrokeCap.Round)
}

@Composable
private fun IconToggleSwitch(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawRoundRect(tint, Offset(w * 0.12f, h * 0.30f), Size(w * 0.76f, h * 0.40f), CornerRadius(h * 0.20f), style = st)
    drawCircle(tint, h * 0.11f, Offset(w * 0.34f, h * 0.50f))
}

@Composable
private fun IconMotionCurve(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    val p = Path().apply {
        moveTo(w * 0.18f, h * 0.76f)
        cubicTo(w * 0.50f, h * 0.76f, w * 0.44f, h * 0.26f, w * 0.80f, h * 0.26f)
    }
    drawPath(p, tint, style = st)
    drawCircle(tint, w * 0.06f, Offset(w * 0.80f, h * 0.26f))
    drawLine(tint, Offset(w * 0.16f, h * 0.50f), Offset(w * 0.34f, h * 0.50f), st.width * 0.85f, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.16f, h * 0.36f), Offset(w * 0.28f, h * 0.36f), st.width * 0.85f, StrokeCap.Round)
}

@Composable
private fun IconLayoutGrid(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawRoundRect(tint, Offset(w * 0.16f, h * 0.16f), Size(w * 0.68f, h * 0.68f), CornerRadius(w * 0.10f), style = st)
    drawLine(tint, Offset(w * 0.16f, h * 0.42f), Offset(w * 0.84f, h * 0.42f), st.width)
    drawLine(tint, Offset(w * 0.48f, h * 0.42f), Offset(w * 0.48f, h * 0.84f), st.width)
}

@Composable
private fun IconPalette(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawArc(tint, 35f, 305f, false, Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.72f), style = st)
    val notch = Path().apply {
        moveTo(w * 0.80f, h * 0.70f)
        quadraticTo(w * 0.58f, h * 0.62f, w * 0.68f, h * 0.82f)
    }
    drawPath(notch, tint, style = st)
    drawCircle(tint, w * 0.055f, Offset(w * 0.34f, h * 0.40f))
    drawCircle(tint, w * 0.055f, Offset(w * 0.50f, h * 0.30f))
    drawCircle(tint, w * 0.055f, Offset(w * 0.68f, h * 0.40f))
    drawCircle(tint, w * 0.055f, Offset(w * 0.34f, h * 0.60f))
}

@Composable
private fun IconShield(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val p = Path().apply {
        moveTo(w * 0.50f, h * 0.14f)
        lineTo(w * 0.80f, h * 0.26f)
        lineTo(w * 0.80f, h * 0.52f)
        cubicTo(w * 0.80f, h * 0.72f, w * 0.64f, h * 0.82f, w * 0.50f, h * 0.88f)
        cubicTo(w * 0.36f, h * 0.82f, w * 0.20f, h * 0.72f, w * 0.20f, h * 0.52f)
        lineTo(w * 0.20f, h * 0.26f)
        close()
    }
    drawPath(p, tint, style = stroke())
}

@Composable
private fun IconSparkle4(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val p = Path().apply {
        moveTo(w * 0.50f, h * 0.14f)
        quadraticTo(w * 0.54f, h * 0.46f, w * 0.86f, h * 0.50f)
        quadraticTo(w * 0.54f, h * 0.54f, w * 0.50f, h * 0.86f)
        quadraticTo(w * 0.46f, h * 0.54f, w * 0.14f, h * 0.50f)
        quadraticTo(w * 0.46f, h * 0.46f, w * 0.50f, h * 0.14f)
        close()
    }
    drawPath(p, tint, style = stroke())
}

@Composable
private fun IconStar5(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val cx = this.size.width * 0.5f; val cy = this.size.height * 0.52f
    val outer = this.size.minDimension * 0.38f
    val inner = outer * 0.44f
    val p = Path()
    for (i in 0 until 10) {
        val a = i * PI / 5.0 - PI / 2.0
        val r = if (i % 2 == 0) outer else inner
        val x = cx + (r * cos(a)).toFloat()
        val y = cy + (r * sin(a)).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, tint, style = stroke())
}

@Composable
private fun IconCloud(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val p = Path().apply {
        moveTo(w * 0.28f, h * 0.72f)
        lineTo(w * 0.74f, h * 0.72f)
        cubicTo(w * 0.88f, h * 0.72f, w * 0.88f, h * 0.46f, w * 0.70f, h * 0.46f)
        cubicTo(w * 0.68f, h * 0.24f, w * 0.36f, h * 0.24f, w * 0.34f, h * 0.46f)
        cubicTo(w * 0.14f, h * 0.46f, w * 0.14f, h * 0.72f, w * 0.28f, h * 0.72f)
        close()
    }
    drawPath(p, tint, style = stroke())
}

@Composable
private fun IconSunrise(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawLine(tint, Offset(w * 0.14f, h * 0.70f), Offset(w * 0.86f, h * 0.70f), st.width, StrokeCap.Round)
    drawArc(tint, 180f, 180f, false, Offset(w * 0.30f, h * 0.50f), Size(w * 0.40f, h * 0.40f), style = st)
    drawLine(tint, Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.36f), st.width, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.26f, h * 0.34f), Offset(w * 0.34f, h * 0.42f), st.width, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.74f, h * 0.34f), Offset(w * 0.66f, h * 0.42f), st.width, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.26f, h * 0.82f), Offset(w * 0.74f, h * 0.82f), st.width * 0.85f, StrokeCap.Round)
}

@Composable
private fun IconCrescentMoon(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val p = Path().apply {
        moveTo(w * 0.62f, h * 0.16f)
        cubicTo(w * 0.28f, h * 0.20f, w * 0.18f, h * 0.56f, w * 0.36f, h * 0.76f)
        cubicTo(w * 0.52f, h * 0.90f, w * 0.78f, h * 0.82f, w * 0.84f, h * 0.64f)
        cubicTo(w * 0.60f, h * 0.68f, w * 0.44f, h * 0.44f, w * 0.62f, h * 0.16f)
        close()
    }
    drawPath(p, tint, style = stroke())
}

@Composable
private fun IconFlipTriangles(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawLine(tint, Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.86f), st.width, StrokeCap.Round)
    val left = Path().apply {
        moveTo(w * 0.38f, h * 0.24f)
        lineTo(w * 0.16f, h * 0.76f)
        lineTo(w * 0.38f, h * 0.76f)
        close()
    }
    val right = Path().apply {
        moveTo(w * 0.62f, h * 0.24f)
        lineTo(w * 0.84f, h * 0.76f)
        lineTo(w * 0.62f, h * 0.76f)
        close()
    }
    drawPath(left, tint, style = st)
    drawPath(right, tint, style = st)
}

@Composable
private fun IconGlobe(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke()
    drawCircle(tint, w * 0.36f, Offset(w * 0.5f, h * 0.5f), style = st)
    drawLine(tint, Offset(w * 0.14f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), st.width * 0.9f)
    drawOval(tint, Offset(w * 0.34f, h * 0.14f), Size(w * 0.32f, h * 0.72f), style = st)
}

@Composable
private fun IconBookmark(tint: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val p = Path().apply {
        moveTo(w * 0.24f, h * 0.16f)
        lineTo(w * 0.76f, h * 0.16f)
        lineTo(w * 0.76f, h * 0.84f)
        lineTo(w * 0.50f, h * 0.66f)
        lineTo(w * 0.24f, h * 0.84f)
        close()
    }
    drawPath(p, tint, style = stroke())
}

@Composable
fun EditorEyedropperIcon(tint: Color, size: Dp = 22.dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke(0.088f)
    val body = Path().apply {
        moveTo(w * 0.16f, h * 0.84f)
        lineTo(w * 0.22f, h * 0.65f)
        lineTo(w * 0.56f, h * 0.31f)
        lineTo(w * 0.69f, h * 0.44f)
        lineTo(w * 0.35f, h * 0.78f)
        close()
    }
    drawPath(body, tint, style = st)
    drawLine(tint, Offset(w * 0.50f, h * 0.25f), Offset(w * 0.75f, h * 0.50f), st.width * 1.15f, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.64f, h * 0.36f), Offset(w * 0.77f, h * 0.23f), st.width * 2.1f, StrokeCap.Round)
}

@Composable
fun EditorLockIcon(tint: Color, size: Dp = 11.dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val sw = (this.size.minDimension * 0.14f).coerceAtLeast(1.1.dp.toPx())
    val shackle = Path().apply {
        moveTo(w * 0.32f, h * 0.46f)
        lineTo(w * 0.32f, h * 0.32f)
        cubicTo(w * 0.32f, h * 0.14f, w * 0.68f, h * 0.14f, w * 0.68f, h * 0.32f)
        lineTo(w * 0.68f, h * 0.46f)
    }
    drawPath(shackle, tint, style = Stroke(width = sw, cap = StrokeCap.Round))
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.22f, h * 0.46f),
        size = Size(w * 0.56f, h * 0.42f),
        cornerRadius = CornerRadius(w * 0.12f),
    )
}

@Composable
fun EditorBackArrowIcon(tint: Color, size: Dp = 18.dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke(0.11f)
    val p = Path().apply {
        moveTo(w * 0.60f, h * 0.22f)
        lineTo(w * 0.30f, h * 0.50f)
        lineTo(w * 0.60f, h * 0.78f)
    }
    drawPath(p, tint, style = st)
}

@Composable
fun EditorPhoneIcon(tint: Color, size: Dp = 18.dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke(0.092f)
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.24f, h * 0.12f),
        size = Size(w * 0.52f, h * 0.76f),
        cornerRadius = CornerRadius(w * 0.12f),
        style = st,
    )
    drawLine(tint, Offset(w * 0.42f, h * 0.75f), Offset(w * 0.58f, h * 0.75f), st.width, StrokeCap.Round)
}

@Composable
fun EditorPhotoPickerIcon(tint: Color, size: Dp = 18.dp) = Canvas(Modifier.size(size)) {
    val w = this.size.width; val h = this.size.height
    val st = stroke(0.09f)
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.14f, h * 0.18f),
        size = Size(w * 0.72f, h * 0.64f),
        cornerRadius = CornerRadius(w * 0.12f),
        style = st,
    )
    drawCircle(tint, radius = w * 0.065f, center = Offset(w * 0.34f, h * 0.38f))
    val hill = Path().apply {
        moveTo(w * 0.19f, h * 0.74f)
        lineTo(w * 0.44f, h * 0.50f)
        lineTo(w * 0.58f, h * 0.64f)
        lineTo(w * 0.69f, h * 0.53f)
        lineTo(w * 0.81f, h * 0.74f)
    }
    drawPath(hill, tint, style = st)
}
