package com.mochyy.mochymusic.ui.appearance

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.R
import kotlin.math.sin

@Composable
fun AppearancePreviewPhone(
    appearance: GeneAppearance,
    screen: PreviewScreen,
    previewDark: Boolean,
    hintText: String?,
    onDismissHint: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = AppearanceStore.resolvedBg(appearance, previewDark)
    val surface = AppearanceStore.resolvedSurface(appearance, previewDark)
    val text = AppearanceStore.resolvedText(appearance, previewDark)
    val subText = AppearanceStore.resolvedSecondaryText(appearance, previewDark)
    val accent = AppearanceStore.resolvedAccent(appearance, previewDark, Color(0xFF4C8DFF))
    val border = AppearanceStore.resolvedBorder(appearance, previewDark)

    val headingFamily = remember(appearance.headingFont, appearance.customFontPath) {
        AppearanceFonts.resolve(appearance.headingFont, appearance.customFontPath)
    }
    val bodyFamily = remember(appearance.bodyFont, appearance.customFontPath) {
        AppearanceFonts.resolve(appearance.bodyFont, appearance.customFontPath)
    }
    val numFamily = remember(appearance.numbersFont, appearance.customFontPath) {
        AppearanceFonts.resolve(appearance.numbersFont, appearance.customFontPath)
    }
    val cardShape = edgeShapeFor(appearance, appearance.cornerRadiusDp.coerceAtMost(24))
    val coverShape = when (appearance.coverMaskShape) {
        "RECT" -> when (appearance.coverCornerStyle) {
            "SHARP" -> RoundedCornerShape(2.dp)
            "CIRCLE" -> CircleShape
            else -> RoundedCornerShape(appearance.coverRadiusDp.coerceIn(0, 26).dp)
        }
        else -> maskShapeFor(appearance.coverMaskShape, appearance.coverRadiusDp)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(bg)
            .border(1.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp)),
    ) {
        // Atmosphere / Texture / Sky / Horizon / Decorations / Particles overlay
        AppearanceAtmosphereOverlay(
            appearance = appearance,
            accent = accent,
            isPlayer = screen == PreviewScreen.PLAYER || screen == PreviewScreen.LYRICS,
            currentScreen = screen,
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Tiny realistic status bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "21:44",
                    color = text.copy(alpha = 0.78f),
                    fontSize = 9.sp,
                    fontFamily = numFamily,
                    fontWeight = FontWeight.SemiBold,
                )
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(text.copy(alpha = 0.16f)),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(5.dp).clip(CircleShape).background(accent))
                    Text("87%", color = text.copy(alpha = 0.78f), fontSize = 8.sp, fontFamily = numFamily)
                }
            }

            // Screen Body
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (screen) {
                    PreviewScreen.HOME -> PreviewHome(appearance, surface, text, subText, accent, border, cardShape, coverShape, headingFamily, bodyFamily, numFamily)
                    PreviewScreen.SEARCH -> PreviewSearch(appearance, surface, text, subText, accent, border, cardShape, coverShape, headingFamily, bodyFamily)
                    PreviewScreen.LIBRARY -> PreviewLibrary(appearance, surface, text, subText, accent, border, cardShape, coverShape, headingFamily, bodyFamily, numFamily)
                    PreviewScreen.LIKED -> PreviewLiked(appearance, surface, text, subText, accent, border, cardShape, coverShape, headingFamily, bodyFamily, numFamily)
                    PreviewScreen.PROFILE -> PreviewProfile(appearance, surface, text, subText, accent, border, cardShape, headingFamily, bodyFamily, numFamily)
                    PreviewScreen.PLAYER -> PreviewPlayer(appearance, bg, surface, text, subText, accent, border, headingFamily, bodyFamily, numFamily)
                    PreviewScreen.LYRICS -> PreviewLyrics(appearance, bg, text, accent)
                    PreviewScreen.SHOWCASE -> PreviewShowcase(appearance, surface, text, subText, accent, border, cardShape, headingFamily, bodyFamily, numFamily)
                }
            }

            // Mini-player + Bottom Navigation on non-fullscreen screens
            if (screen != PreviewScreen.PLAYER && screen != PreviewScreen.LYRICS) {
                PreviewMiniPlayer(appearance, surface, text, subText, accent, border, bodyFamily)
                PreviewBottomNav(appearance, surface, text, subText, accent, border, bodyFamily, activeScreen = screen)
            }
        }

        // Contextual floating tooltip bubble (matches video 72s, 780s, 1224s, 1344s, 1392s, 1440s)
        AnimatedVisibility(
            visible = !hintText.isNullOrBlank(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp, start = 10.dp, end = 10.dp),
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xE6141418))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                    .clickable { onDismissHint() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = hintText.orEmpty(),
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(12.dp),
                )
            }
        }
    }
}

private fun Modifier.surfaceStyled(
    appearance: GeneAppearance,
    surface: Color,
    border: Color,
    shape: Shape,
): Modifier {
    val bgCol = when (appearance.surfaceMaterial) {
        "GLASS" -> surface.copy(alpha = 0.42f)
        "OUTLINE" -> Color.Transparent
        "PAPER" -> surface.copy(alpha = 0.96f)
        "METAL" -> surface.copy(alpha = 0.85f)
        else -> surface.copy(alpha = 0.86f)
    }
    val elev = if (appearance.shadowEnabled) (appearance.shadowStrength * 8f + appearance.volumeDepth * 6f).dp else 0.dp
    val borderWidth = if (appearance.surfaceMaterial == "OUTLINE") 1.2.dp else (0.6f + appearance.edgeHighlight * 0.9f).dp
    val mod = this
        .then(if (elev > 0.5.dp) Modifier.shadow(elev, shape, clip = false) else Modifier)
        .clip(shape)
        .background(
            if (appearance.surfaceMaterial == "METAL") {
                Brush.linearGradient(
                    listOf(
                        bgCol.copy(alpha = 0.95f),
                        Color.White.copy(alpha = 0.14f * appearance.lightStrength),
                        bgCol.copy(alpha = 0.85f),
                    ),
                )
            } else {
                Brush.verticalGradient(listOf(bgCol, bgCol))
            },
        )
        .border(borderWidth, border, shape)
    return mod
}

@Composable
private fun PreviewHome(
    a: GeneAppearance,
    surface: Color,
    text: Color,
    subText: Color,
    accent: Color,
    border: Color,
    cardShape: Shape,
    coverShape: Shape,
    headingFamily: androidx.compose.ui.text.font.FontFamily,
    bodyFamily: androidx.compose.ui.text.font.FontFamily,
    numFamily: androidx.compose.ui.text.font.FontFamily,
) {
    val pad = when (a.screenMarginMode) {
        "COMPACT" -> 7.dp
        "WIDE" -> 14.dp
        else -> 10.dp
    }
    val gap = (7f * a.density).dp
    val hidden = remember(a.homeSectionsHidden) { a.homeSectionsHidden.split(",").filter { it.isNotBlank() }.toSet() }
    val sections = remember(a.homeSectionsOrder) { a.homeSectionsOrder.split(",").filter { it.isNotBlank() } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = pad, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        if (a.homeShowGreeting) {
            val greet = when (a.homeGreetingStyle) {
                "MINIMAL" -> "GeneMusic"
                "PERSONAL" -> "Добрый вечер, слушатель"
                else -> "Главная"
            }
            Text(
                text = AppearanceFonts.applyCase(greet, a.headingCase),
                color = text,
                fontFamily = headingFamily,
                fontWeight = AppearanceFonts.adjustedWeight(FontWeight.Bold, a.headingWeightDelta),
                fontSize = (15f * a.textScale).sp,
                letterSpacing = a.headingTracking.em,
            )
        }

        if (a.homeHeroStyle != "NONE") {
            val heroH = when (a.homeHeroStyle) {
                "FULLSCREEN" -> 110.dp
                "COMPACT" -> 52.dp
                else -> 76.dp
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroH)
                    .surfaceStyled(a, surface, border, cardShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(accent.copy(alpha = 0.42f), Color(0xFF141826).copy(alpha = 0.85f)),
                        ),
                    )
                    .padding(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = AppearanceFonts.applyCase("Моя волна", a.headingCase),
                            color = Color.White,
                            fontFamily = headingFamily,
                            fontWeight = AppearanceFonts.adjustedWeight(FontWeight.Bold, a.headingWeightDelta),
                            fontSize = (12f * a.textScale).sp,
                        )
                        if (a.homeHeroStyle != "COMPACT") {
                            Text(
                                text = when (a.homeHeroInside) {
                                    "CLOUD" -> "Облако частиц"
                                    "COVER" -> "По вашим трекам"
                                    "BG" -> "Чистый поток"
                                    else -> "Бесконечный микс"
                                },
                                color = Color.White.copy(alpha = 0.72f),
                                fontFamily = bodyFamily,
                                fontSize = (9f * a.textScale).sp,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(if (a.homeHeroStyle == "COMPACT") 26.dp else 34.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        sections.filter { it !in hidden }.take(4).forEach { sec ->
            val title = when (sec) {
                "yours" -> "Твоё"
                "quick" -> "Быстрый доступ"
                "sotd" -> "Песня дня"
                "time" -> "Время в музыке"
                "now" -> "Сейчас слушают"
                "chart" -> "В топе чартов"
                "history" -> "История"
                "releases" -> "Новые релизы"
                "artists" -> "Артисты"
                else -> sec
            }
            Text(
                text = AppearanceFonts.applyCase(title, a.headingCase),
                color = text,
                fontFamily = headingFamily,
                fontWeight = AppearanceFonts.adjustedWeight(FontWeight.SemiBold, a.headingWeightDelta),
                fontSize = (11f * a.textScale).sp,
                letterSpacing = a.headingTracking.em,
            )
            if (sec == "chart" || sec == "history") {
                PreviewTrackRow("Весь этот мир", "Космонавтов нет", "3:41", 1, a, surface, text, subText, accent, border, cardShape, coverShape, bodyFamily, numFamily)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("Ночной драйв" to Color(0xFF3949AB), "Эхо города" to Color(0xFF00897B), "Синт-волна" to Color(0xFF8E24AA)).forEach { (name, c) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .surfaceStyled(a, surface, border, cardShape)
                                .padding(5.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(coverShape)
                                    .background(Brush.linearGradient(listOf(c, accent.copy(alpha = 0.7f)))),
                            )
                            Text(
                                name,
                                color = text,
                                fontFamily = bodyFamily,
                                fontSize = (8.5f * a.textScale).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewSearch(
    a: GeneAppearance,
    surface: Color,
    text: Color,
    subText: Color,
    accent: Color,
    border: Color,
    cardShape: Shape,
    coverShape: Shape,
    headingFamily: androidx.compose.ui.text.font.FontFamily,
    bodyFamily: androidx.compose.ui.text.font.FontFamily,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Поиск", color = text, fontFamily = headingFamily, fontWeight = FontWeight.Bold, fontSize = (15f * a.textScale).sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (a.fieldStyle == "LINE") Modifier.border(1.dp, border, RoundedCornerShape(4.dp))
                    else Modifier.surfaceStyled(a, surface, border, cardShape)
                )
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Rounded.Search, null, tint = subText, modifier = Modifier.size(13.dp))
            Text("Треки, артисты, тексты...", color = subText, fontFamily = bodyFamily, fontSize = (9.5f * a.textScale).sp)
        }
        val genres = listOf("Инди" to Color(0xFF5C6BC0), "Электроника" to Color(0xFF26A69A), "Рок" to Color(0xFFEF5350), "Чилл" to Color(0xFFAB47BC))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            genres.take(2).forEach { (g, c) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(cardShape)
                        .background(Brush.linearGradient(listOf(c.copy(alpha = 0.85f), c.copy(alpha = 0.45f))))
                        .padding(8.dp),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    Text(g, color = Color.White, fontFamily = headingFamily, fontWeight = FontWeight.Bold, fontSize = (10f * a.textScale).sp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            genres.drop(2).forEach { (g, c) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(cardShape)
                        .background(Brush.linearGradient(listOf(c.copy(alpha = 0.85f), c.copy(alpha = 0.45f))))
                        .padding(8.dp),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    Text(g, color = Color.White, fontFamily = headingFamily, fontWeight = FontWeight.Bold, fontSize = (10f * a.textScale).sp)
                }
            }
        }
        Text("Недавние", color = subText, fontFamily = bodyFamily, fontSize = (9f * a.textScale).sp)
        PreviewTrackRow("Северное сияние", "M83", "4:12", 1, a, surface, text, subText, accent, border, cardShape, coverShape, bodyFamily, bodyFamily)
    }
}

@Composable
private fun PreviewLibrary(
    a: GeneAppearance,
    surface: Color,
    text: Color,
    subText: Color,
    accent: Color,
    border: Color,
    cardShape: Shape,
    coverShape: Shape,
    headingFamily: androidx.compose.ui.text.font.FontFamily,
    bodyFamily: androidx.compose.ui.text.font.FontFamily,
    numFamily: androidx.compose.ui.text.font.FontFamily,
) {
    val hidden = remember(a.libTabsHidden) { a.libTabsHidden.split(",").filter { it.isNotBlank() }.toSet() }
    val tabs = remember(a.libTabsOrder) { a.libTabsOrder.split(",").filter { it.isNotBlank() && it !in hidden } }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text("Медиатека", color = text, fontFamily = headingFamily, fontWeight = FontWeight.Bold, fontSize = (15f * a.textScale).sp)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            tabs.take(4).forEachIndexed { idx, t ->
                val lbl = when (t) {
                    "playlists" -> "Плейлисты"
                    "albums" -> "Альбомы"
                    "artists" -> "Артисты"
                    "downloads" -> "Скачано"
                    "local" -> "Локальные"
                    else -> "История"
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (idx == 0) accent else surface.copy(alpha = 0.8f))
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                ) {
                    Text(lbl, color = if (idx == 0) Color.White else text, fontFamily = bodyFamily, fontSize = (8f * a.textScale).sp)
                }
            }
        }
        val tracks = listOf(
            Triple("Весь этот мир", "Космонавтов нет", "3:41"),
            Triple("Ночной экспресс", "Электрофорез", "4:08"),
            Triple("Стеклянный лес", "Молчат Дома", "3:22"),
            Triple("Тихий океан", "Свидание", "2:57"),
        )
        if (a.libViewMode == "GRID") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                tracks.take(2).forEachIndexed { i, (t, ar, _) ->
                    Column(
                        modifier = Modifier.weight(1f).surfaceStyled(a, surface, border, cardShape).padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            Modifier.fillMaxWidth().aspectRatio(1f).clip(coverShape)
                                .background(if (i == 0) accent.copy(alpha = 0.65f) else Color(0xFF7E57C2)),
                        )
                        Text(t, color = text, fontFamily = bodyFamily, fontSize = (9f * a.textScale).sp, maxLines = 1)
                        Text(ar, color = subText, fontFamily = bodyFamily, fontSize = (7.5f * a.textScale).sp, maxLines = 1)
                    }
                }
            }
        } else {
            tracks.forEachIndexed { i, (t, ar, dur) ->
                PreviewTrackRow(t, ar, dur, i + 1, a, surface, text, subText, accent, border, cardShape, coverShape, bodyFamily, numFamily)
            }
        }
    }
}

@Composable
private fun PreviewLiked(
    a: GeneAppearance,
    surface: Color,
    text: Color,
    subText: Color,
    accent: Color,
    border: Color,
    cardShape: Shape,
    coverShape: Shape,
    headingFamily: androidx.compose.ui.text.font.FontFamily,
    bodyFamily: androidx.compose.ui.text.font.FontFamily,
    numFamily: androidx.compose.ui.text.font.FontFamily,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Playlist Header with frame & decorations (Category 28: Шапки)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(
                    when (a.libHeaderStyle) {
                        "NONE" -> surface.copy(alpha = 0.4f)
                        "AURA" -> accent.copy(alpha = 0.25f)
                        else -> Color(0xFF0E1B36)
                    },
                )
                .then(
                    when (a.playlistHeaderFrame) {
                        "CELL", "DOUBLE" -> Modifier.border(a.playlistHeaderFrameWidth.dp, accent.copy(alpha = 0.8f), cardShape)
                        "NEON" -> Modifier.border((a.playlistHeaderFrameWidth + 1).dp, accent, cardShape)
                        else -> Modifier.border(0.8.dp, border, cardShape)
                    },
                )
                .padding(10.dp),
        ) {
            if (a.playlistHeaderDecor != "NONE") {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val c = when (a.playlistHeaderDecor) {
                        "SNOW_CAPS" -> Color.White.copy(alpha = 0.7f)
                        "GARLAND" -> Color(0xFFFFD54F).copy(alpha = 0.8f)
                        else -> Color(0xFF4CAF50).copy(alpha = 0.7f)
                    }
                    drawRect(c, Offset.Zero, androidx.compose.ui.geometry.Size(size.width, 5.dp.toPx()))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(
                    painter = painterResource(R.drawable.liked_cover_art),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size((48f * a.libHeaderIconScale).coerceIn(34f, 64f).dp).clip(coverShape),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Мне нравится", color = Color.White, fontFamily = headingFamily, fontWeight = FontWeight.Bold, fontSize = (13f * a.textScale).sp)
                    Text("128 треков · 7 ч 14 мин", color = Color.White.copy(alpha = 0.7f), fontFamily = numFamily, fontSize = (8.5f * a.textScale).sp)
                }
            }
        }
        PreviewTrackRow("Midnight City", "M83", "4:03", 1, a, surface, text, subText, accent, border, cardShape, coverShape, bodyFamily, numFamily)
        PreviewTrackRow("Nightcall", "Kavinsky", "4:18", 2, a, surface, text, subText, accent, border, cardShape, coverShape, bodyFamily, numFamily)
        PreviewTrackRow("After Dark", "Mr.Kitty", "4:19", 3, a, surface, text, subText, accent, border, cardShape, coverShape, bodyFamily, numFamily)
    }
}

@Composable
private fun PreviewProfile(
    a: GeneAppearance,
    surface: Color,
    text: Color,
    subText: Color,
    accent: Color,
    border: Color,
    cardShape: Shape,
    headingFamily: androidx.compose.ui.text.font.FontFamily,
    bodyFamily: androidx.compose.ui.text.font.FontFamily,
    numFamily: androidx.compose.ui.text.font.FontFamily,
) {
    val numText = when (a.numberFormat) {
        "SHORT" -> "12,3 тыс."
        "COMPACT" -> "12345"
        else -> "12 345"
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().surfaceStyled(a, surface, border, cardShape).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(maskShapeFor(a.avatarMaskShape, 20))
                    .background(Brush.linearGradient(listOf(accent, Color(0xFF7C4DFF)))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Person, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Column {
                Text("Профиль Gene", color = text, fontFamily = headingFamily, fontWeight = FontWeight.Bold, fontSize = (12f * a.textScale).sp)
                Text("$numText прослушиваний", color = subText, fontFamily = numFamily, fontSize = (9f * a.textScale).sp)
            }
        }
        // Desktop widget preview
        Column(
            modifier = Modifier.fillMaxWidth().surfaceStyled(a, surface, border, cardShape).padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text("Виджет рабочего стола", color = subText, fontFamily = bodyFamily, fontSize = (8f * a.textScale).sp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (a.widgetStyle == "COVER") accent.copy(alpha = 0.35f) else surface)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(24.dp).clip(RoundedCornerShape(6.dp)).background(accent))
                    Column {
                        Text("Весь этот мир", color = text, fontFamily = bodyFamily, fontWeight = FontWeight.SemiBold, fontSize = (9f * a.textScale).sp)
                        Text("GeneMusic", color = subText, fontFamily = bodyFamily, fontSize = (7.5f * a.textScale).sp)
                    }
                }
                Icon(Icons.Rounded.Pause, null, tint = text, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun PreviewPlayer(
    a: GeneAppearance,
    bg: Color,
    surface: Color,
    text: Color,
    subText: Color,
    accent: Color,
    border: Color,
    headingFamily: androidx.compose.ui.text.font.FontFamily,
    bodyFamily: androidx.compose.ui.text.font.FontFamily,
    numFamily: androidx.compose.ui.text.font.FontFamily,
) {
    val playerTitleFamily = remember(a.playerTitleFont, a.customFontPath) {
        AppearanceFonts.resolve(a.playerTitleFont, a.customFontPath)
    }
    val coverShape = if (a.coverMaskShape != "RECT") {
        maskShapeFor(a.coverMaskShape, a.playerCoverRadiusDp)
    } else {
        RoundedCornerShape(a.playerCoverRadiusDp.coerceIn(0, 36).dp)
    }

    val backdropBrush = when (a.playerBackdrop) {
        "NONE", "THEME" -> Brush.verticalGradient(listOf(bg, bg))
        "TONE" -> Brush.verticalGradient(listOf(accent.copy(alpha = 0.45f), bg))
        else -> Brush.verticalGradient(listOf(accent.copy(alpha = 0.60f), Color(0xFF0A0D18)))
    }

    val blocks = remember(a.playerBlocksOrder) { a.playerBlocksOrder.split(",").filter { it.isNotBlank() } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropBrush)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top mini bar
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("⌄", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            Text("Мне нравится", color = Color.White, fontFamily = bodyFamily, fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
            Text("⋮", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
        }

        blocks.forEach { block ->
            when (block) {
                "cover" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(a.playerCoverScale.coerceIn(0.54f, 0.88f))
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(coverShape)
                                .background(Brush.linearGradient(listOf(Color(0xFF1D4ED8), accent, Color(0xFF0B1120)))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.liked_cover_art),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        CoverDecorationOverlay(
                            decor = a.playerCoverDecor,
                            accent = accent,
                            frame = a.playerCoverFrame,
                            frameWidthDp = a.playerCoverFrameWidth,
                            radiusDp = a.playerCoverRadiusDp,
                        )
                    }
                }
                "title" -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (a.lyricsAlign == "CENTER") Alignment.CenterHorizontally else Alignment.Start,
                    ) {
                        Text(
                            text = "Весь этот мир",
                            color = Color.White,
                            fontFamily = playerTitleFamily,
                            fontWeight = AppearanceFonts.adjustedWeight(FontWeight.Bold, a.playerTitleWeightDelta),
                            fontSize = (a.playerTitleSizeSp * 0.62f).coerceIn(11f, 20f).sp,
                            letterSpacing = a.playerTitleTracking.em,
                            maxLines = 1,
                        )
                        Text(
                            text = "Космонавтов нет",
                            color = Color.White.copy(alpha = 0.68f),
                            fontFamily = bodyFamily,
                            fontSize = 9.5.sp,
                        )
                    }
                }
                "controls" -> {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Seekbar matching playerProgressStyle
                        Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
                            val midY = size.height / 2f
                            val progX = size.width * 0.44f
                            when (a.playerProgressStyle) {
                                "WAVE" -> {
                                    val p = Path()
                                    var x = 0f
                                    while (x <= progX) {
                                        val y = midY + sin(x * 0.28f) * 3.dp.toPx()
                                        if (x == 0f) p.moveTo(x, y) else p.lineTo(x, y)
                                        x += 4f
                                    }
                                    drawPath(p, accent, style = Stroke(2.2.dp.toPx()))
                                    drawLine(Color.White.copy(alpha = 0.25f), Offset(progX, midY), Offset(size.width, midY), 2.dp.toPx())
                                }
                                "DOTS" -> {
                                    for (i in 0..16) {
                                        val dx = size.width * (i / 16f)
                                        drawCircle(if (dx <= progX) accent else Color.White.copy(alpha = 0.28f), 2.2.dp.toPx(), Offset(dx, midY))
                                    }
                                }
                                "THICK", "PILL" -> {
                                    val h = if (a.playerProgressStyle == "THICK") 6.dp.toPx() else 4.dp.toPx()
                                    drawLine(Color.White.copy(alpha = 0.22f), Offset(0f, midY), Offset(size.width, midY), h)
                                    drawLine(accent, Offset(0f, midY), Offset(progX, midY), h)
                                }
                                else -> {
                                    drawLine(Color.White.copy(alpha = 0.22f), Offset(0f, midY), Offset(size.width, midY), 2.5.dp.toPx())
                                    drawLine(accent, Offset(0f, midY), Offset(progX, midY), 2.5.dp.toPx())
                                    drawCircle(Color.White, 4.dp.toPx(), Offset(progX, midY))
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("1:36", color = Color.White.copy(alpha = 0.6f), fontSize = 8.sp, fontFamily = numFamily)
                            Text("3:41", color = Color.White.copy(alpha = 0.6f), fontSize = 8.sp, fontFamily = numFamily)
                        }
                        // Transport row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            val playSize = if (a.playerLayout == "LARGE") 42.dp else 34.dp
                            Box(
                                modifier = Modifier
                                    .size(playSize)
                                    .clip(CircleShape)
                                    .background(if (a.playerLayout == "NO_CIRCLE") Color.Transparent else Color.White),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Pause,
                                    null,
                                    tint = if (a.playerLayout == "NO_CIRCLE") Color.White else Color.Black,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewLyrics(
    a: GeneAppearance,
    bg: Color,
    text: Color,
    accent: Color,
) {
    val lyricsFamily = remember(a.lyricsFont, a.customFontPath) {
        AppearanceFonts.resolve(a.lyricsFont, a.customFontPath)
    }
    val align = when (a.lyricsAlign) {
        "CENTER" -> TextAlign.Center
        else -> TextAlign.Start
    }
    val lines = listOf(
        "Сквозь неоновый свет и туман",
        "Мы летим над спящей рекой",
        "Весь этот мир сегодня наш",
        "И музыка держит пульс ночной",
        "Не выключай этот звук до утра",
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                when (a.lyricsBg) {
                    "THEME" -> bg
                    "TONE" -> accent.copy(alpha = 0.35f)
                    else -> Color(0xFF0D1426)
                },
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
    ) {
        lines.forEachIndexed { idx, line ->
            val active = idx == 2
            val sizeSp = (a.lyricsSizeSp * 0.62f * if (active && a.lyricsHighlight == "LARGER") 1.18f else 1f).coerceIn(10f, 22f)
            val color = when {
                active && a.lyricsHighlight == "ACCENT" -> accent
                active -> Color.White
                else -> Color.White.copy(alpha = 0.38f)
            }
            Text(
                text = AppearanceFonts.applyCase(line, a.lyricsCase),
                color = color,
                fontFamily = lyricsFamily,
                fontWeight = AppearanceFonts.adjustedWeight(if (active) FontWeight.Bold else FontWeight.Medium, a.lyricsWeightDelta),
                fontSize = sizeSp.sp,
                letterSpacing = a.lyricsTracking.em,
                textAlign = align,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PreviewShowcase(
    a: GeneAppearance,
    surface: Color,
    text: Color,
    subText: Color,
    accent: Color,
    border: Color,
    cardShape: Shape,
    headingFamily: androidx.compose.ui.text.font.FontFamily,
    bodyFamily: androidx.compose.ui.text.font.FontFamily,
    numFamily: androidx.compose.ui.text.font.FontFamily,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Витрина", color = text, fontFamily = headingFamily, fontWeight = FontWeight.Bold, fontSize = (14f * a.textScale).sp)

        // Material & edge card
        Column(
            modifier = Modifier.fillMaxWidth().surfaceStyled(a, surface, border, cardShape).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("Плитка · ${a.surfaceMaterial}", color = text, fontFamily = headingFamily, fontWeight = FontWeight.SemiBold, fontSize = (11f * a.textScale).sp)
            Text("Свет ${(a.lightStrength * 100).toInt()}% · Край ${a.edgeStyle}", color = subText, fontFamily = bodyFamily, fontSize = (8.5f * a.textScale).sp)
        }

        // Buttons row
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            val btnShape = edgeShapeFor(a, (a.cornerRadiusDp * 0.8f).toInt())
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(btnShape)
                    .background(if (a.buttonStyle == "OUTLINE") Color.Transparent else if (a.buttonStyle == "GLASS") accent.copy(alpha = 0.28f) else accent)
                    .border(1.dp, accent, btnShape)
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Кнопка", color = if (a.buttonStyle == "OUTLINE") accent else Color.White, fontFamily = bodyFamily, fontWeight = FontWeight.SemiBold, fontSize = 9.5.sp)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .surfaceStyled(a, surface, border, btnShape)
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Вторичная", color = text, fontFamily = bodyFamily, fontSize = 9.5.sp)
            }
        }

        // Switch & Slider preview
        Row(
            modifier = Modifier.fillMaxWidth().surfaceStyled(a, surface, border, cardShape).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Переключатель", color = text, fontFamily = bodyFamily, fontSize = 9.5.sp)
            Box(
                modifier = Modifier
                    .width(32.dp)
                    .height(18.dp)
                    .clip(CircleShape)
                    .background(accent)
                    .padding(2.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(Color.White))
            }
        }

        // Slider bar
        Canvas(modifier = Modifier.fillMaxWidth().height(16.dp).padding(horizontal = 4.dp)) {
            val y = size.height / 2f
            val thick = a.sliderThickness.coerceIn(2f, 10f).dp.toPx() * 0.6f
            drawLine(border, Offset(0f, y), Offset(size.width, y), thick)
            drawLine(accent, Offset(0f, y), Offset(size.width * 0.62f, y), thick)
            when (a.sliderThumb) {
                "BAR" -> drawLine(Color.White, Offset(size.width * 0.62f, y - 6.dp.toPx()), Offset(size.width * 0.62f, y + 6.dp.toPx()), 2.5.dp.toPx())
                "CIRCLE" -> drawCircle(Color.White, 5.dp.toPx(), Offset(size.width * 0.62f, y))
            }
        }

        // Chips & Badges
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("Чип 1", "Чип 2", "NEW").forEachIndexed { idx, label ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (idx == 0) accent.copy(alpha = 0.25f) else surface)
                        .border(1.dp, if (idx == 0) accent else border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(label, color = if (idx == 0) accent else text, fontFamily = numFamily, fontSize = 8.5.sp)
                }
            }
        }
    }
}

@Composable
private fun PreviewTrackRow(
    title: String,
    artist: String,
    duration: String,
    index: Int,
    a: GeneAppearance,
    surface: Color,
    text: Color,
    subText: Color,
    accent: Color,
    border: Color,
    cardShape: Shape,
    coverShape: Shape,
    bodyFamily: androidx.compose.ui.text.font.FontFamily,
    numFamily: androidx.compose.ui.text.font.FontFamily,
) {
    val rowBg = when {
        a.rowSplitStyle == "ZEBRA" && index % 2 == 0 -> surface.copy(alpha = 0.45f)
        a.listBlockStyle == "SEPARATE" -> surface.copy(alpha = 0.72f)
        else -> Color.Transparent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(rowBg)
            .padding(horizontal = 6.dp, vertical = (4.5f * a.rowHeightScale).dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (a.rowShowIndex) {
            Text("$index", color = subText, fontFamily = numFamily, fontSize = 8.5.sp, modifier = Modifier.width(12.dp))
        }
        if (a.rowShowCover) {
            val sz = (a.listCoverSizeDp * 0.56f).coerceIn(22f, 34f).dp
            Box(
                modifier = Modifier
                    .size(sz)
                    .clip(coverShape)
                    .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.7f), Color(0xFF283593)))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.MusicNote, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(12.dp))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = text, fontFamily = bodyFamily, fontWeight = FontWeight.Medium, fontSize = (9.5f * a.textScale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (a.rowShowExplicit && index == 1) {
                    Box(Modifier.clip(RoundedCornerShape(2.dp)).background(subText.copy(alpha = 0.25f)).padding(horizontal = 2.dp)) {
                        Text("E", color = subText, fontSize = 6.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text(
                if (a.rowShowSource) "$artist · YT" else artist,
                color = subText,
                fontFamily = bodyFamily,
                fontSize = (8f * a.textScale).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (a.rowShowDownloaded && index <= 2) {
            Icon(Icons.Rounded.DownloadDone, null, tint = accent, modifier = Modifier.size(11.dp))
        }
        if (a.rowShowDuration) {
            val durStr = when (a.durationFormat) {
                "PRIME" -> duration.replace(":", "'") + "\""
                "MIN" -> "4 мин"
                else -> duration
            }
            Text(durStr, color = subText, fontFamily = numFamily, fontSize = 8.sp)
        }
    }
    if (a.dividerStyle == "LINE" || a.rowSplitStyle == "LINE") {
        Box(Modifier.fillMaxWidth().height(0.5.dp).background(border.copy(alpha = 0.5f)))
    }
}

@Composable
private fun PreviewMiniPlayer(
    a: GeneAppearance,
    surface: Color,
    text: Color,
    subText: Color,
    accent: Color,
    border: Color,
    bodyFamily: androidx.compose.ui.text.font.FontFamily,
) {
    val shape = when (a.miniShape) {
        "BAR" -> RoundedCornerShape(0.dp)
        "ISLAND" -> RoundedCornerShape(22.dp)
        "NAV_DOCK" -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        else -> RoundedCornerShape(14.dp)
    }
    val bg = when (a.miniBg) {
        "TONE", "COVER" -> accent.copy(alpha = 0.34f)
        "GLASS" -> surface.copy(alpha = 0.65f)
        else -> surface
    }
    val btns = remember(a.miniButtonsOrder, a.miniButtonsHidden) {
        val hid = a.miniButtonsHidden.split(",").toSet()
        a.miniButtonsOrder.split(",").filter { it.isNotBlank() && it !in hid }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (a.miniShape == "BAR") 0.dp else 8.dp, vertical = 3.dp)
            .clip(shape)
            .background(bg)
            .border(0.7.dp, border, shape),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            val cShape = if (a.miniCoverStyle == "SQUARE") RoundedCornerShape(5.dp) else CircleShape
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(cShape)
                    .background(Brush.linearGradient(listOf(accent, Color(0xFF1A237E)))),
                contentAlignment = Alignment.Center,
            ) {
                if (a.miniCoverStyle == "VINYL") {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(Color.Black))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Весь этот мир", color = text, fontFamily = bodyFamily, fontWeight = FontWeight.SemiBold, fontSize = 8.5.sp, maxLines = 1)
                Text("Космонавтов нет", color = subText, fontFamily = bodyFamily, fontSize = 7.sp, maxLines = 1)
            }
            btns.take(3).forEach { b ->
                val icon = when (b) {
                    "prev" -> Icons.Rounded.SkipPrevious
                    "next" -> Icons.Rounded.SkipNext
                    "like" -> Icons.Rounded.Favorite
                    "queue" -> Icons.Rounded.QueueMusic
                    "close" -> Icons.Rounded.Close
                    else -> Icons.Rounded.Pause
                }
                Icon(icon, null, tint = if (b == "like") accent else text, modifier = Modifier.size(14.dp))
            }
        }
        if (a.miniProgress == "LINE" || a.miniProgress == "FILL") {
            Box(Modifier.fillMaxWidth().height(if (a.miniProgress == "FILL") 3.dp else 1.8.dp).background(border.copy(alpha = 0.3f))) {
                Box(Modifier.fillMaxWidth(0.46f).fillMaxHeight().background(accent))
            }
        }
    }
}

@Composable
private fun PreviewBottomNav(
    a: GeneAppearance,
    surface: Color,
    text: Color,
    subText: Color,
    accent: Color,
    border: Color,
    bodyFamily: androidx.compose.ui.text.font.FontFamily,
    activeScreen: PreviewScreen,
) {
    val tabs = remember(a.navTabsOrder) { a.navTabsOrder.split(",").filter { it.isNotBlank() } }
    val navBg = when (a.navBg) {
        "TRANSPARENT" -> Color.Transparent
        "GLASS" -> surface.copy(alpha = 0.65f)
        else -> surface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (a.navCapsule == "PILL") 10.dp else 0.dp, vertical = if (a.navCapsule == "PILL") 4.dp else 0.dp)
            .clip(if (a.navCapsule == "PILL") RoundedCornerShape(18.dp) else RoundedCornerShape(0.dp))
            .background(navBg)
            .border(if (a.navCapsule == "PILL") 0.7.dp else 0.dp, border, RoundedCornerShape(18.dp))
            .padding(vertical = 5.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEach { t ->
            val isActive = (t == "home" && activeScreen == PreviewScreen.HOME) ||
                (t == "search" && activeScreen == PreviewScreen.SEARCH) ||
                (t == "library" && (activeScreen == PreviewScreen.LIBRARY || activeScreen == PreviewScreen.LIKED)) ||
                (t == "profile" && activeScreen == PreviewScreen.PROFILE)
            val icon = when (t) {
                "search" -> Icons.Rounded.Search
                "library" -> Icons.Rounded.LibraryMusic
                "profile" -> Icons.Rounded.Person
                else -> Icons.Rounded.Home
            }
            val label = when (t) {
                "search" -> a.customLabelSearch.ifBlank { "Поиск" }
                "library" -> a.customLabelLibrary.ifBlank { "Медиатека" }
                "profile" -> a.customLabelProfile.ifBlank { "Профиль" }
                else -> a.customLabelHome.ifBlank { "Главная" }
            }
            val showLbl = a.navLabels == "ALL" || (a.navLabels == "SELECTED" && isActive)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isActive && (a.navIndicator == "SOLID" || a.navIndicator == "GLASS")) {
                            accent.copy(alpha = if (a.navIndicator == "SOLID") 0.25f else 0.14f)
                        } else Color.Transparent,
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Icon(icon, null, tint = if (isActive) accent else subText, modifier = Modifier.size((13f * a.iconSizeScale).coerceIn(10f, 17f).dp))
                if (showLbl) {
                    Text(label, color = if (isActive) accent else subText, fontFamily = bodyFamily, fontSize = 6.5.sp, maxLines = 1)
                }
                if (isActive && a.navIndicator == "DOT") {
                    Box(Modifier.size(3.dp).clip(CircleShape).background(accent))
                }
                if (isActive && a.navIndicator == "LINE") {
                    Box(Modifier.width(12.dp).height(1.5.dp).background(accent))
                }
            }
        }
    }
}
