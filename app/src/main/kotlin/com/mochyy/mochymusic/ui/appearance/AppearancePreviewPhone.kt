package com.mochyy.mochymusic.ui.appearance

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.ui.theme.ClaudeSerif

private val PreviewAccentSeed = Color(0xFFFF6A3D)

@Composable
internal fun AppearancePreviewPhone(
    config: AppearanceConfig,
    screen: PreviewScreenKind,
    previewDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val effectiveDark = when (config.themeMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> previewDark
    }
    val bg = AppearanceStore.resolvedBackground(config, effectiveDark)
    val surface = AppearanceStore.resolvedSurface(config, effectiveDark)
    val ink = AppearanceStore.resolvedText(config, effectiveDark)
    val accent = AppearanceStore.resolvedAccent(config, effectiveDark, PreviewAccentSeed)
    val onAccent = if (accent.luminance() > 0.55f) Color.Black else Color.White
    val fontFamily = when (config.fontPreset) {
        "CLAUDE" -> ClaudeSerif
        "MONO" -> FontFamily.Monospace
        else -> FontFamily.SansSerif
    }
    val headingWeight = when (config.headingWeight) {
        500 -> FontWeight.Medium
        600 -> FontWeight.SemiBold
        900 -> FontWeight.Black
        else -> FontWeight.Bold
    }
    val bodyWeight = when (config.textWeight) {
        300 -> FontWeight.Light
        500 -> FontWeight.Medium
        600 -> FontWeight.SemiBold
        else -> FontWeight.Normal
    }
    val tracking = (config.letterSpacingPercent * 0.04f).sp
    val textScale = (config.textScalePercent / 100f).coerceIn(0.85f, 1.2f)
    val densityScale = (config.densityPercent / 100f).coerceIn(0.85f, 1.25f)
    val coverRadius = (config.coverRadiusDp * 0.55f).dp
    val cardRadius = (config.cardRadiusDp * 0.55f).dp
    val btnRadius = (config.buttonRadiusDp * 0.55f).dp

    val ctx = PreviewStyleCtx(
        config = config,
        dark = effectiveDark,
        bg = bg,
        surface = surface,
        ink = ink,
        accent = accent,
        onAccent = onAccent,
        fontFamily = fontFamily,
        headingWeight = headingWeight,
        bodyWeight = bodyWeight,
        tracking = tracking,
        textScale = textScale,
        densityScale = densityScale,
        coverRadius = coverRadius,
        cardRadius = cardRadius,
        btnRadius = btnRadius,
    )

    val phoneShape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .aspectRatio(0.47f)
            .clip(phoneShape)
            .border(1.2.dp, Color.White.copy(alpha = 0.14f), phoneShape),
    ) {
        AppearanceBackgroundLayer(config = config, dark = effectiveDark, accentSeed = PreviewAccentSeed)

        Column(Modifier.fillMaxSize()) {
            // Subtle status bar spacing inside phone mockup
            Spacer(Modifier.height(10.dp))
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (screen) {
                    PreviewScreenKind.HOME -> PreviewHome(ctx)
                    PreviewScreenKind.SEARCH -> PreviewSearch(ctx)
                    PreviewScreenKind.LIBRARY -> PreviewLibrary(ctx)
                    PreviewScreenKind.PLAYLIST -> PreviewPlaylist(ctx)
                    PreviewScreenKind.PROFILE -> PreviewProfile(ctx)
                    PreviewScreenKind.PLAYER -> PreviewPlayer(ctx)
                    PreviewScreenKind.LYRICS -> PreviewLyrics(ctx)
                    PreviewScreenKind.SHOWCASE -> PreviewShowcase(ctx)
                }
            }
            if (screen != PreviewScreenKind.PLAYER && screen != PreviewScreenKind.LYRICS) {
                PreviewMiniPlayer(ctx)
                PreviewBottomNav(ctx, active = screen)
            }
        }

        AppearanceAtmosphereOverlay(config = config, accent = accent)
    }
}

private data class PreviewStyleCtx(
    val config: AppearanceConfig,
    val dark: Boolean,
    val bg: Color,
    val surface: Color,
    val ink: Color,
    val accent: Color,
    val onAccent: Color,
    val fontFamily: FontFamily,
    val headingWeight: FontWeight,
    val bodyWeight: FontWeight,
    val tracking: androidx.compose.ui.unit.TextUnit,
    val textScale: Float,
    val densityScale: Float,
    val coverRadius: Dp,
    val cardRadius: Dp,
    val btnRadius: Dp,
) {
    fun heading(text: String): String = if (config.uppercaseHeadings) text.uppercase() else text

    fun surfaceModifier(radius: Dp = cardRadius): Modifier {
        val shape = RoundedCornerShape(radius)
        return when (config.surfaceMaterial) {
            "GLASS" -> Modifier
                .clip(shape)
                .background(surface.copy(alpha = if (dark) 0.42f else 0.65f))
                .border(0.75.dp, ink.copy(alpha = 0.16f), shape)
            "PAPER" -> Modifier
                .clip(shape)
                .background(if (dark) Color(0xFF1F1E1C) else Color(0xFFF7F4EE))
                .border(0.5.dp, ink.copy(alpha = 0.08f), shape)
            "METAL" -> Modifier
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            surface.copy(alpha = 0.95f),
                            if (dark) Color(0xFF2D2E34) else Color(0xFFE2E4EA),
                            surface.copy(alpha = 0.9f),
                        )
                    )
                )
                .border(0.8.dp, ink.copy(alpha = 0.2f), shape)
            else -> Modifier.clip(shape).background(surface)
        }
    }
}

@Composable
private fun PreviewDivider(ctx: PreviewStyleCtx) {
    when (ctx.config.dividerStyle) {
        "LINE" -> Box(Modifier.fillMaxWidth().height(0.6.dp).background(ctx.ink.copy(alpha = 0.12f)))
        "DOTS" -> Canvas(Modifier.fillMaxWidth().height(4.dp)) {
            var x = 2f
            while (x < size.width) {
                drawCircle(ctx.ink.copy(alpha = 0.2f), radius = 1f, center = Offset(x, size.height / 2f))
                x += 8f
            }
        }
        else -> Spacer(Modifier.height(2.dp))
    }
}

@Composable
private fun PreviewHome(ctx: PreviewStyleCtx) {
    val gap = (6f * ctx.densityScale).dp
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        if (ctx.config.homeHeroStyle != "NONE") {
            val heroHeight = when (ctx.config.homeHeroStyle) {
                "FULLSCREEN" -> 110.dp
                "FULL" -> 82.dp
                else -> 54.dp
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroHeight)
                    .then(ctx.surfaceModifier(ctx.cardRadius))
                    .background(
                        Brush.verticalGradient(
                            listOf(ctx.accent.copy(alpha = 0.35f), ctx.surface.copy(alpha = 0.45f))
                        )
                    )
                    .padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.size(16.dp).clip(CircleShape).background(ctx.accent), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = ctx.onAccent, modifier = Modifier.size(11.dp))
                        }
                        Text(
                            ctx.heading("Рекомендации"),
                            fontFamily = ctx.fontFamily,
                            fontWeight = ctx.headingWeight,
                            letterSpacing = ctx.tracking,
                            fontSize = (11f * ctx.textScale).sp,
                            color = ctx.ink,
                            maxLines = 1,
                        )
                    }
                    if (ctx.config.showGreeting && ctx.config.homeHeroStyle != "COMPACT") {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "Поток по твоим вкусам",
                            fontFamily = ctx.fontFamily,
                            fontWeight = ctx.bodyWeight,
                            fontSize = (7.5f * ctx.textScale).sp,
                            color = ctx.ink.copy(alpha = 0.65f),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Text(
            ctx.heading("В топе чартов"),
            fontFamily = ctx.fontFamily,
            fontWeight = ctx.headingWeight,
            letterSpacing = ctx.tracking,
            fontSize = (10f * ctx.textScale).sp,
            color = ctx.ink,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
            PreviewTileCard(ctx, "Понравившиеся", "36 треков", useLikedArt = true, modifier = Modifier.weight(1f))
            PreviewTileCard(ctx, "Чёрный воз", "Баста", useLikedArt = false, modifier = Modifier.weight(1f))
        }
        PreviewDivider(ctx)
        PreviewTrackMiniRow(ctx, "Моя игра (feat. Guf)", "Баста")
        PreviewDivider(ctx)
        PreviewTrackMiniRow(ctx, "Солнца не видно", "Баста, Бумбокс")
    }
}

@Composable
private fun PreviewTileCard(
    ctx: PreviewStyleCtx,
    title: String,
    subtitle: String,
    useLikedArt: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(ctx.coverRadius))
                .background(ctx.accent.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
        ) {
            if (useLikedArt) {
                Image(
                    painter = painterResource(R.drawable.liked_cover_art),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(ctx.accent.copy(alpha = 0.65f), ctx.surface))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.LibraryMusic, null, tint = ctx.ink.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(title, fontFamily = ctx.fontFamily, fontWeight = ctx.headingWeight, fontSize = (8f * ctx.textScale).sp, color = ctx.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(subtitle, fontFamily = ctx.fontFamily, fontWeight = ctx.bodyWeight, fontSize = (6.8f * ctx.textScale).sp, color = ctx.ink.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PreviewTrackMiniRow(ctx: PreviewStyleCtx, title: String, artist: String) {
    val rowPad = (3f * (ctx.config.rowHeightPercent / 100f)).dp
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = rowPad),
    ) {
        Box(
            Modifier
                .size(22.dp)
                .clip(RoundedCornerShape((ctx.config.coverRadiusDp * 0.35f).dp))
                .background(ctx.accent.copy(alpha = 0.32f)),
        )
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontFamily = ctx.fontFamily, fontWeight = ctx.headingWeight, fontSize = (8.2f * ctx.textScale).sp, color = ctx.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(artist, fontFamily = ctx.fontFamily, fontWeight = ctx.bodyWeight, fontSize = (6.8f * ctx.textScale).sp, color = ctx.ink.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Rounded.MoreHoriz, null, tint = ctx.ink.copy(alpha = 0.5f), modifier = Modifier.size(12.dp))
    }
}

@Composable
private fun PreviewSearch(ctx: PreviewStyleCtx) {
    Column(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().height(26.dp).then(ctx.surfaceModifier(ctx.btnRadius)).padding(horizontal = 8.dp),
        ) {
            Icon(Icons.Rounded.Search, null, tint = ctx.ink.copy(alpha = 0.5f), modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(5.dp))
            Text("Поиск треков...", fontFamily = ctx.fontFamily, fontSize = (8f * ctx.textScale).sp, color = ctx.ink.copy(alpha = 0.5f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("Всё", "Треки", "Артисты").forEachIndexed { idx, chip ->
                Box(
                    Modifier
                        .clip(RoundedCornerShape(ctx.btnRadius))
                        .background(if (idx == 0) ctx.accent else ctx.surface)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(chip, fontFamily = ctx.fontFamily, fontSize = (7.2f * ctx.textScale).sp, color = if (idx == 0) ctx.onAccent else ctx.ink)
                }
            }
        }
        PreviewTrackMiniRow(ctx, "Солнца не видно", "Баста, Бумбокс")
        PreviewDivider(ctx)
        PreviewTrackMiniRow(ctx, "Моя игра", "Баста, Guf")
        PreviewDivider(ctx)
        PreviewTrackMiniRow(ctx, "Сансара", "Баста")
    }
}

@Composable
private fun PreviewLibrary(ctx: PreviewStyleCtx) {
    Column(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(ctx.heading("Медиатека"), fontFamily = ctx.fontFamily, fontWeight = ctx.headingWeight, letterSpacing = ctx.tracking, fontSize = (11f * ctx.textScale).sp, color = ctx.ink)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .then(ctx.surfaceModifier(ctx.cardRadius))
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.liked_cover_art),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(30.dp).clip(RoundedCornerShape(ctx.coverRadius)),
                )
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text("Понравившиеся", fontFamily = ctx.fontFamily, fontWeight = ctx.headingWeight, fontSize = (8.5f * ctx.textScale).sp, color = ctx.ink)
                    Text("36 треков", fontFamily = ctx.fontFamily, fontSize = (6.8f * ctx.textScale).sp, color = ctx.ink.copy(alpha = 0.6f))
                }
                Box(Modifier.size(20.dp).clip(CircleShape).background(ctx.accent), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = ctx.onAccent, modifier = Modifier.size(13.dp))
                }
            }
        }
        if (ctx.config.libraryLayout == "GRID") {
            val cols = when (ctx.config.libraryCardSize) {
                "SMALL" -> 3
                "LARGE" -> 1
                else -> 2
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(cols) { i ->
                    PreviewTileCard(ctx, if (i == 0) "Скачанное" else "Рэп", "${12 + i * 7} треков", useLikedArt = false, modifier = Modifier.weight(1f))
                }
            }
        } else {
            PreviewTrackMiniRow(ctx, "Скачанное", "58 треков")
            PreviewDivider(ctx)
            PreviewTrackMiniRow(ctx, "История", "158 треков")
            PreviewDivider(ctx)
            PreviewTrackMiniRow(ctx, "Рэп", "37 треков")
        }
    }
}

@Composable
private fun PreviewPlaylist(ctx: PreviewStyleCtx) {
    Column(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
                .clip(RoundedCornerShape(ctx.coverRadius))
                .background(ctx.surface),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.liked_cover_art),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text(ctx.heading("Мне нравится"), fontFamily = ctx.fontFamily, fontWeight = ctx.headingWeight, letterSpacing = ctx.tracking, fontSize = (10.5f * ctx.textScale).sp, color = ctx.ink)
                Text("36 треков • 2 ч 19 мин", fontFamily = ctx.fontFamily, fontSize = (6.8f * ctx.textScale).sp, color = ctx.ink.copy(alpha = 0.6f))
            }
            Box(Modifier.size(22.dp).clip(CircleShape).background(ctx.accent), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.PlayArrow, null, tint = ctx.onAccent, modifier = Modifier.size(14.dp))
            }
        }
        PreviewDivider(ctx)
        PreviewTrackMiniRow(ctx, "Моя игра", "Баста")
        PreviewDivider(ctx)
        PreviewTrackMiniRow(ctx, "Чёрный воз", "Ноггано")
    }
}

@Composable
private fun PreviewProfile(ctx: PreviewStyleCtx) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(ctx.accent.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Person, null, tint = ctx.ink, modifier = Modifier.size(24.dp))
        }
        Text(ctx.heading("GeneMusic"), fontFamily = ctx.fontFamily, fontWeight = ctx.headingWeight, letterSpacing = ctx.tracking, fontSize = (11.5f * ctx.textScale).sp, color = ctx.ink)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            Box(
                Modifier.weight(1f).height(22.dp).clip(RoundedCornerShape(ctx.btnRadius)).background(ctx.accent),
                contentAlignment = Alignment.Center,
            ) {
                Text("Профиль", fontFamily = ctx.fontFamily, fontWeight = FontWeight.SemiBold, fontSize = (7.2f * ctx.textScale).sp, color = ctx.onAccent)
            }
            Box(
                Modifier.weight(1f).height(22.dp).then(ctx.surfaceModifier(ctx.btnRadius)),
                contentAlignment = Alignment.Center,
            ) {
                Text("Оформление", fontFamily = ctx.fontFamily, fontSize = (7.2f * ctx.textScale).sp, color = ctx.ink)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("17 ч" to "Время", "158" to "Треков", "33" to "Артиста").forEach { (num, lbl) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).then(ctx.surfaceModifier(ctx.cardRadius)).padding(vertical = 6.dp),
                ) {
                    Text(num, fontFamily = ctx.fontFamily, fontWeight = ctx.headingWeight, fontSize = (9.5f * ctx.textScale).sp, color = ctx.ink)
                    Text(lbl, fontFamily = ctx.fontFamily, fontSize = (6.2f * ctx.textScale).sp, color = ctx.ink.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
private fun PreviewPlayer(ctx: PreviewStyleCtx) {
    val playerBg = when (ctx.config.playerBackdrop) {
        "NONE" -> Brush.verticalGradient(listOf(Color(0xFF0A0A0A), Color(0xFF0A0A0A)))
        "COLOR" -> Brush.verticalGradient(listOf(Color(0xFF3A2814), Color(0xFF3A2814)))
        "COMBINED" -> Brush.linearGradient(listOf(Color(0xFF4A3118), Color(0xFF060606), Color(0xFF2B1C0E)))
        "COVER" -> Brush.verticalGradient(listOf(ctx.accent.copy(alpha = 0.5f), Color(0xFF09090B)))
        else -> Brush.verticalGradient(listOf(Color(0xFF4A3318), Color(0xFF23180C), Color(0xFF050505)))
    }
    val align = when (ctx.config.playerTitleAlign) {
        "CENTER" -> TextAlign.Center
        "END" -> TextAlign.End
        else -> TextAlign.Start
    }
    Column(
        modifier = Modifier.fillMaxSize().background(playerBg).padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("⌄", color = Color.White, fontSize = 11.sp)
            Text("Понравившиеся", color = Color.White, fontSize = 7.5.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, modifier = Modifier.weight(1f), maxLines = 1)
            Icon(Icons.Rounded.MoreHoriz, null, tint = Color.White, modifier = Modifier.size(11.dp))
        }
        Spacer(Modifier.weight(1f))
        val coverFraction = ctx.config.playerCoverScale.coerceIn(0.54f, 0.86f)
        val coverShape = RoundedCornerShape((ctx.config.coverRadiusDp * 0.7f).dp)
        val frameMod = when (ctx.config.playerCoverFrame) {
            "THIN" -> Modifier.border(ctx.config.playerCoverFrameWidth.dp, Color.White.copy(alpha = 0.45f), coverShape)
            "GLOW" -> Modifier.border((ctx.config.playerCoverFrameWidth + 1).dp, ctx.accent.copy(alpha = 0.85f), coverShape)
            "DOUBLE" -> Modifier.border(ctx.config.playerCoverFrameWidth.dp, Color.White.copy(alpha = 0.7f), coverShape).padding(3.dp)
            else -> Modifier
        }
        Box(
            modifier = Modifier
                .fillMaxWidth(coverFraction)
                .aspectRatio(1f)
                .then(frameMod)
                .clip(coverShape),
        ) {
            Image(
                painter = painterResource(R.drawable.liked_cover_art),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            CoverDecorationOverlay(decor = ctx.config.playerCoverDecor, accent = ctx.accent)
        }
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                ctx.heading("Моя игра (feat. Guf)"),
                fontFamily = ctx.fontFamily,
                fontWeight = ctx.headingWeight,
                letterSpacing = ctx.tracking,
                fontSize = (10.5f * ctx.textScale).sp,
                color = Color.White,
                textAlign = align,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(4.dp))
            Box(Modifier.size(18.dp).clip(RoundedCornerShape(6.dp)).background(Color.White.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Favorite, null, tint = Color.White, modifier = Modifier.size(10.dp))
            }
            Spacer(Modifier.width(4.dp))
            Box(Modifier.size(18.dp).clip(RoundedCornerShape(6.dp)).background(Color.White.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Share, null, tint = Color.White, modifier = Modifier.size(10.dp))
            }
        }
        Text("Баста", fontFamily = ctx.fontFamily, fontSize = (7.8f * ctx.textScale).sp, color = Color.White.copy(alpha = 0.65f), textAlign = align, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        PreviewSliderBar(ctx, Color.White)
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.Shuffle, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(11.dp))
            Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(15.dp))
            val playShape = when (ctx.config.playerPlayShape) {
                "SQUARE" -> RoundedCornerShape(8.dp)
                else -> CircleShape
            }
            val playBg = if (ctx.config.playerPlayShape == "PLAIN") Color.Transparent else Color.White
            val playTint = if (ctx.config.playerPlayShape == "PLAIN") Color.White else Color.Black
            Box(Modifier.size(26.dp).clip(playShape).background(playBg), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Pause, null, tint = playTint, modifier = Modifier.size(15.dp))
            }
            Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(15.dp))
            Icon(Icons.Rounded.Repeat, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(11.dp))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.12f)).padding(vertical = 4.dp),
            ) {
                Icon(Icons.Rounded.Equalizer, null, tint = Color.White, modifier = Modifier.size(10.dp))
                Icon(Icons.Rounded.FavoriteBorder, null, tint = Color.White, modifier = Modifier.size(10.dp))
                Icon(Icons.Rounded.Share, null, tint = Color.White, modifier = Modifier.size(10.dp))
            }
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.12f)).padding(vertical = 4.dp),
            ) {
                Icon(Icons.Rounded.Download, null, tint = Color.White, modifier = Modifier.size(10.dp))
                Icon(Icons.Rounded.Repeat, null, tint = Color.White, modifier = Modifier.size(10.dp))
                Icon(Icons.Rounded.QueueMusic, null, tint = Color.White, modifier = Modifier.size(10.dp))
            }
        }
    }
}

@Composable
private fun PreviewLyrics(ctx: PreviewStyleCtx) {
    val lWeight = when (ctx.config.lyricsWeight) {
        500 -> FontWeight.Medium
        600 -> FontWeight.SemiBold
        else -> FontWeight.Bold
    }
    val lSize = (ctx.config.lyricsSizeSp * 0.42f).sp
    val lTrack = (ctx.config.lyricsTracking * 0.04f).sp
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ctx.accent.copy(alpha = 0.35f), Color(0xFF0A0A0C))))
            .padding(horizontal = 12.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
    ) {
        Text("Здесь даже солнца не видно", fontFamily = ctx.fontFamily, fontWeight = lWeight, fontSize = lSize, letterSpacing = lTrack, color = Color.White.copy(alpha = 0.35f))
        Text(
            "Говорит: «Зачем нам эта война?»",
            fontFamily = ctx.fontFamily,
            fontWeight = lWeight,
            fontSize = lSize,
            letterSpacing = lTrack,
            color = if (ctx.config.lyricsGlow) ctx.accent else Color.White,
        )
        Text("Посмотри, как горят города", fontFamily = ctx.fontFamily, fontWeight = lWeight, fontSize = lSize, letterSpacing = lTrack, color = Color.White.copy(alpha = 0.4f))
        Text("Над головой облака...", fontFamily = ctx.fontFamily, fontWeight = lWeight, fontSize = lSize, letterSpacing = lTrack, color = Color.White.copy(alpha = 0.25f))
    }
}

@Composable
private fun PreviewShowcase(ctx: PreviewStyleCtx) {
    Column(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(ctx.heading("Витрина"), fontFamily = ctx.fontFamily, fontWeight = ctx.headingWeight, letterSpacing = ctx.tracking, fontSize = (11f * ctx.textScale).sp, color = ctx.ink)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.clip(RoundedCornerShape(ctx.btnRadius)).background(ctx.accent).padding(horizontal = 10.dp, vertical = 5.dp)) {
                Text("▶ Слушать", fontFamily = ctx.fontFamily, fontWeight = FontWeight.SemiBold, fontSize = (7.5f * ctx.textScale).sp, color = ctx.onAccent)
            }
            Box(Modifier.then(ctx.surfaceModifier(ctx.btnRadius)).padding(horizontal = 9.dp, vertical = 5.dp)) {
                Text("Поделиться", fontFamily = ctx.fontFamily, fontSize = (7.5f * ctx.textScale).sp, color = ctx.ink)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            // Active switch mockup
            Box(Modifier.width(22.dp).height(12.dp).clip(CircleShape).background(ctx.accent).padding(2.dp), contentAlignment = Alignment.CenterEnd) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(ctx.onAccent))
            }
            listOf("Рок", "Джаз", "Инди").forEachIndexed { idx, tag ->
                Box(
                    Modifier
                        .clip(RoundedCornerShape(ctx.btnRadius))
                        .background(if (idx == 0) ctx.ink else ctx.surface)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                    Text(tag, fontFamily = ctx.fontFamily, fontSize = (7f * ctx.textScale).sp, color = if (idx == 0) ctx.bg else ctx.ink)
                }
            }
        }
        PreviewSliderBar(ctx, ctx.accent)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().height(22.dp).then(ctx.surfaceModifier(ctx.btnRadius)).padding(horizontal = 7.dp),
        ) {
            Icon(Icons.Rounded.Search, null, tint = ctx.ink.copy(alpha = 0.5f), modifier = Modifier.size(10.dp))
            Spacer(Modifier.width(4.dp))
            Text("Поиск", fontFamily = ctx.fontFamily, fontSize = (7.2f * ctx.textScale).sp, color = ctx.ink.copy(alpha = 0.5f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.weight(1f).height(34.dp).then(ctx.surfaceModifier(ctx.cardRadius)))
            Box(Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(ctx.cardRadius)).background(ctx.accent.copy(alpha = 0.85f)))
        }
    }
}

@Composable
private fun PreviewSliderBar(ctx: PreviewStyleCtx, activeColor: Color) {
    val barH = (ctx.config.sliderThicknessDp * 0.75f).coerceIn(2f, 8f).dp
    Box(Modifier.fillMaxWidth().height(12.dp), contentAlignment = Alignment.CenterStart) {
        Box(Modifier.fillMaxWidth().height(barH).clip(CircleShape).background(activeColor.copy(alpha = 0.24f)))
        Box(Modifier.fillMaxWidth(0.55f).height(barH).clip(CircleShape).background(activeColor))
        when (ctx.config.sliderThumb) {
            "CIRCLE" -> Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier.fillMaxWidth(0.55f),
            ) {
                Box(Modifier.size((barH + 5.dp)).clip(CircleShape).background(activeColor))
            }
            "BAR" -> Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier.fillMaxWidth(0.55f),
            ) {
                Box(Modifier.width(3.dp).height(11.dp).clip(CircleShape).background(activeColor))
            }
            else -> Unit
        }
    }
}

@Composable
private fun PreviewMiniPlayer(ctx: PreviewStyleCtx) {
    val shape = when (ctx.config.miniPlayerShape) {
        "BAR" -> RoundedCornerShape(4.dp)
        "ISLAND" -> RoundedCornerShape(16.dp)
        else -> RoundedCornerShape(14.dp)
    }
    val hPad = when (ctx.config.miniPlayerShape) {
        "BAR" -> 0.dp
        "ISLAND" -> 12.dp
        else -> 7.dp
    }
    val bgMod = when (ctx.config.miniPlayerBg) {
        "GLASS" -> Modifier.clip(shape).background(ctx.surface.copy(alpha = 0.55f)).border(0.6.dp, ctx.ink.copy(alpha = 0.16f), shape)
        "COVER_TINT" -> Modifier.clip(shape).background(ctx.accent.copy(alpha = 0.35f))
        "COVER" -> Modifier.clip(shape).background(Brush.horizontalGradient(listOf(ctx.accent.copy(alpha = 0.55f), ctx.surface)))
        else -> Modifier.clip(shape).background(ctx.surface)
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = hPad, vertical = 4.dp).then(bgMod)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 5.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.liked_cover_art),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(18.dp).clip(RoundedCornerShape(4.dp)),
            )
            Spacer(Modifier.width(5.dp))
            Column(Modifier.weight(1f)) {
                Text("Весь этот мир", fontFamily = ctx.fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 7.sp, color = ctx.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Баста", fontFamily = ctx.fontFamily, fontSize = 6.sp, color = ctx.ink.copy(alpha = 0.6f), maxLines = 1)
            }
            Icon(Icons.Rounded.PlayArrow, null, tint = ctx.ink, modifier = Modifier.size(12.dp))
        }
        if (ctx.config.miniPlayerProgress) {
            Box(Modifier.fillMaxWidth().height(1.5.dp).background(ctx.ink.copy(alpha = 0.12f))) {
                Box(Modifier.fillMaxWidth(0.48f).fillMaxHeight().background(ctx.accent))
            }
        }
    }
}

@Composable
private fun PreviewBottomNav(ctx: PreviewStyleCtx, active: PreviewScreenKind) {
    val navMod = when (ctx.config.navCapsuleStyle) {
        "FLAT" -> Modifier.fillMaxWidth().background(ctx.surface.copy(alpha = 0.92f))
        "GLASS" -> Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 5.dp)
            .clip(CircleShape)
            .background(ctx.surface.copy(alpha = 0.55f))
            .border(0.6.dp, ctx.ink.copy(alpha = 0.16f), CircleShape)
        else -> Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 5.dp)
            .clip(CircleShape)
            .background(ctx.surface)
    }
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        modifier = navMod.padding(vertical = 5.dp),
    ) {
        val tabs = listOf(
            Triple(PreviewScreenKind.HOME, Icons.Rounded.Home, "Главная"),
            Triple(PreviewScreenKind.SEARCH, Icons.Rounded.Search, "Поиск"),
            Triple(PreviewScreenKind.LIBRARY, Icons.Rounded.LibraryMusic, "Медиа"),
            Triple(PreviewScreenKind.PROFILE, Icons.Rounded.Person, "Профиль"),
        )
        tabs.forEach { (kind, icon, label) ->
            val on = active == kind
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(if (on) ctx.ink else Color.Transparent)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                    Icon(icon, null, tint = if (on) ctx.bg else ctx.ink.copy(alpha = 0.55f), modifier = Modifier.size(11.dp))
                }
                if (ctx.config.navShowLabels) {
                    Text(label, fontFamily = ctx.fontFamily, fontSize = 5.5.sp, color = if (on) ctx.ink else ctx.ink.copy(alpha = 0.55f), maxLines = 1)
                }
            }
        }
    }
}
