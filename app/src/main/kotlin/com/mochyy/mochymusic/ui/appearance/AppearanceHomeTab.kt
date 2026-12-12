package com.mochyy.mochymusic.ui.appearance

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mochyy.mochymusic.R

internal val CustomizeMuted = Color(0xFF8E8E93)
internal val CustomizeOrange = Color(0xFFE85A2A)
internal val CustomizePanelBg = Color(0xFF0D0D0E)
internal val CustomizeCardBg = Color(0xFF18181B)
internal val CustomizeCardActiveBg = Color(0xFF232328)
internal val CustomizePillBg = Color(0xFF26262A)

enum class HomeSubTab(val id: String, val label: String) {
    SECTIONS("sections", "Секции"),
    HERO("hero", "Герой"),
}

enum class HomeSectionDef(val id: String, val label: String) {
    QUICK("quick", "Быстрый доступ"),
    SOTD("sotd", "Песня дня"),
    TIME("time", "Время в музыке"),
    MIXES("mixes", "Миксы"),
    NOW("now", "Сейчас слушают"),
    CHART("chart", "Чарт"),
    HISTORY("history", "История"),
    RELEASES("releases", "Новые релизы"),
    ARTISTS("artists", "Артисты"),
    USER_PLAYLISTS("user_playlists", "Плейлисты пользователей"),
    PODCASTS("podcasts", "Подкасты"),
    TOP_LISTENERS("top_listeners", "Топ слушателей"),
    ;

    companion object {
        fun byId(id: String): HomeSectionDef? = entries.firstOrNull { it.id == id }
    }
}

enum class HomeHeroMode(val id: String, val label: String) {
    FULLSCREEN("FULLSCREEN", "Весь экран"),
    FULL("FULL", "Полный"),
    COMPACT("COMPACT", "Компактный"),
    NONE("NONE", "Без героя"),
}

fun normalizedHomeSectionsOrder(raw: String): List<String> {
    val valid = HomeSectionDef.entries.map { it.id }
    val validSet = valid.toSet()
    val parsed = raw.split(',').map { it.trim() }.filter { it in validSet }.distinct()
    return parsed + valid.filter { it !in parsed }
}

fun homeHiddenSet(raw: String): Set<String> =
    raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()

fun toggleHomeSectionVisibility(a: GeneAppearance, sectionId: String): GeneAppearance {
    val hidden = homeHiddenSet(a.homeSectionsHidden).toMutableSet()
    if (!hidden.add(sectionId)) hidden.remove(sectionId)
    return a.copy(homeSectionsHidden = hidden.joinToString(","))
}

fun isHomeSubTabModified(a: GeneAppearance, tab: HomeSubTab): Boolean {
    val d = GeneAppearance()
    return when (tab) {
        HomeSubTab.SECTIONS -> normalizedHomeSectionsOrder(a.homeSectionsOrder) != normalizedHomeSectionsOrder(d.homeSectionsOrder) ||
            homeHiddenSet(a.homeSectionsHidden).isNotEmpty()
        HomeSubTab.HERO -> a.homeHeroStyle != d.homeHeroStyle
    }
}

fun hasAnyHomeModified(a: GeneAppearance): Boolean =
    HomeSubTab.entries.any { isHomeSubTabModified(a, it) }

fun resetHomeAppearance(a: GeneAppearance): GeneAppearance {
    val d = GeneAppearance()
    return a.copy(
        homeSectionsOrder = d.homeSectionsOrder,
        homeSectionsHidden = d.homeSectionsHidden,
        homeHeroStyle = d.homeHeroStyle,
    )
}

@Composable
fun AppearanceHomeTab(
    draft: GeneAppearance,
    activeSubTab: HomeSubTab,
    onSelectSubTab: (HomeSubTab) -> Unit,
    onUpdateAppearance: (next: GeneAppearance, coalesceKey: String?) -> Unit,
    onRequestReset: () -> Unit,
) {
    val currentDraft by rememberUpdatedState(draft)
    val anyModified = remember(draft) { hasAnyHomeModified(draft) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 6.dp),
    ) {
        AppearanceSubTabBar(
            items = HomeSubTab.entries,
            activeItem = activeSubTab,
            idOf = { it.id },
            labelOf = { it.label },
            isModified = { isHomeSubTabModified(draft, it) },
            anyModified = anyModified,
            onSelect = onSelectSubTab,
            onReset = onRequestReset,
        )

        AnimatedContent(
            targetState = activeSubTab,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "home_tab_content",
            modifier = Modifier.fillMaxSize(),
        ) { tab ->
            when (tab) {
                HomeSubTab.SECTIONS -> {
                    val order = remember(draft.homeSectionsOrder) { normalizedHomeSectionsOrder(draft.homeSectionsOrder) }
                    val hidden = remember(draft.homeSectionsHidden) { homeHiddenSet(draft.homeSectionsHidden) }
                    AppearanceReorderableVisibilityList(
                        ids = order,
                        hiddenIds = hidden,
                        labelOf = { HomeSectionDef.byId(it)?.label ?: it },
                        onReorder = { nextOrder ->
                            onUpdateAppearance(
                                currentDraft.copy(homeSectionsOrder = nextOrder.joinToString(",")),
                                "home_sections_order",
                            )
                        },
                        onToggleVisibility = { id ->
                            onUpdateAppearance(toggleHomeSectionVisibility(currentDraft, id), null)
                        },
                    )
                }

                HomeSubTab.HERO -> {
                    HomeHeroSelector(
                        selectedId = draft.homeHeroStyle,
                        onSelect = { mode ->
                            onUpdateAppearance(currentDraft.copy(homeHeroStyle = mode.id), null)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeroSelector(
    selectedId: String,
    onSelect: (HomeHeroMode) -> Unit,
) {
    val accent = AppearanceStore.resolvedAccent(LocalGeneAppearance.current, dark = true)
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = "Размер верхнего блока рекомендаций",
            color = CustomizeMuted,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            HomeHeroMode.entries.forEach { mode ->
                val selected = selectedId == mode.id
                val borderColor by animateColorAsState(
                    targetValue = if (selected) accent else Color.White.copy(alpha = 0.08f),
                    animationSpec = tween(160),
                    label = "hero_mode_border",
                )
                val bgColor by animateColorAsState(
                    targetValue = if (selected) CustomizeCardActiveBg else CustomizeCardBg,
                    animationSpec = tween(160),
                    label = "hero_mode_bg",
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgColor)
                        .border(1.2.dp, borderColor, RoundedCornerShape(14.dp))
                        .clickable { onSelect(mode) }
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                ) {
                    HeroSchematicPreview(mode = mode, active = selected, accent = accent)
                    Text(
                        text = mode.label,
                        color = if (selected) Color.White else CustomizeMuted,
                        fontSize = 11.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroSchematicPreview(
    mode: HomeHeroMode,
    active: Boolean,
    accent: Color,
) {
    val heroFill = if (active) accent.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.22f)
    val rowFill = Color.White.copy(alpha = if (active) 0.22f else 0.12f)
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .width(42.dp)
            .height(50.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF101013))
            .border(0.75.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(8.dp))
            .padding(4.dp),
    ) {
        when (mode) {
            HomeHeroMode.FULLSCREEN -> {
                Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(5.dp)).background(heroFill))
                Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(2.dp)).background(rowFill))
            }
            HomeHeroMode.FULL -> {
                Box(Modifier.fillMaxWidth().height(22.dp).clip(RoundedCornerShape(5.dp)).background(heroFill))
                Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(2.dp)).background(rowFill))
                Box(Modifier.fillMaxWidth(0.75f).height(6.dp).clip(RoundedCornerShape(2.dp)).background(rowFill))
            }
            HomeHeroMode.COMPACT -> {
                Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(4.dp)).background(heroFill))
                Box(Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(2.dp)).background(rowFill))
                Box(Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(2.dp)).background(rowFill))
                Box(Modifier.fillMaxWidth(0.7f).height(7.dp).clip(RoundedCornerShape(2.dp)).background(rowFill))
            }
            HomeHeroMode.NONE -> {
                Spacer(Modifier.height(2.dp))
                Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(3.dp)).background(rowFill))
                Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(3.dp)).background(rowFill))
                Box(Modifier.fillMaxWidth(0.8f).height(8.dp).clip(RoundedCornerShape(3.dp)).background(rowFill))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Shared internal UI primitives reused by AppearanceHomeTab & AppearanceLibraryTab
// ---------------------------------------------------------------------------

@Composable
internal fun <T> AppearanceSubTabBar(
    items: List<T>,
    activeItem: T,
    idOf: (T) -> String,
    labelOf: (T) -> String,
    isModified: (T) -> Boolean,
    anyModified: Boolean,
    onSelect: (T) -> Unit,
    onReset: () -> Unit,
) {
    val rowState = rememberLazyListState()
    LaunchedEffect(activeItem) {
        val idx = items.indexOf(activeItem)
        if (idx >= 0) rowState.animateScrollToItem(idx)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp),
    ) {
        LazyRow(
            state = rowState,
            contentPadding = PaddingValues(start = 16.dp, end = if (anyModified) 108.dp else 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize(),
        ) {
            items(items, key = idOf) { item ->
                val selected = item == activeItem
                val modified = isModified(item)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(item) }
                        .padding(vertical = 4.dp),
                ) {
                    Text(
                        text = labelOf(item),
                        color = if (selected) Color.White else CustomizeMuted,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                    )
                    if (modified) {
                        Box(
                            modifier = Modifier
                                .size(4.5.dp)
                                .clip(CircleShape)
                                .background(CustomizeOrange),
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = anyModified,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(140)),
            modifier = Modifier.align(Alignment.CenterEnd),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.28f to CustomizePanelBg.copy(alpha = 0.94f),
                                1.0f to CustomizePanelBg,
                            ),
                        ),
                    )
                    .padding(start = 22.dp, end = 12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onReset() }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                ) {
                    val resetTint = Color.White.copy(alpha = 0.72f)
                    EditorResetIcon(tint = resetTint, size = 14.dp)
                    Text(
                        text = "Сбросить",
                        color = resetTint,
                        fontSize = 12.5.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
internal fun AppearanceReorderableVisibilityList(
    ids: List<String>,
    hiddenIds: Set<String>,
    labelOf: (String) -> String,
    onReorder: (List<String>) -> Unit,
    onToggleVisibility: (String) -> Unit,
) {
    val currentIds by rememberUpdatedState(ids)
    val currentOnReorder by rememberUpdatedState(onReorder)
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val gapPx = with(density) { 6.dp.toPx() }
    var rowStridePx by remember { mutableFloatStateOf(with(density) { 50.dp.toPx() }) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        itemsIndexed(ids, key = { _, id -> id }) { _, id ->
            val hidden = id in hiddenIds
            val isDragging = draggingId == id
            val scale by animateFloatAsState(
                targetValue = if (isDragging) 1.02f else 1f,
                animationSpec = tween(140),
                label = "drag_scale",
            )
            val rowModifier = if (isDragging) {
                Modifier
            } else {
                Modifier.animateItem()
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = rowModifier
                    .fillMaxWidth()
                    .zIndex(if (isDragging) 10f else 0f)
                    .onSizeChanged { rowStridePx = (it.height + gapPx).coerceAtLeast(36f) }
                    .graphicsLayer {
                        translationY = if (isDragging) dragOffsetY else 0f
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (isDragging) CustomizeCardActiveBg else CustomizeCardBg.copy(alpha = if (hidden) 0.55f else 1f))
                    .border(
                        width = if (isDragging) 1.dp else 0.75.dp,
                        color = if (isDragging) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.06f),
                        shape = RoundedCornerShape(13.dp),
                    )
                    .padding(horizontal = 10.dp, vertical = 9.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .pointerInput(id) {
                            detectVerticalDragGestures(
                                onDragStart = {
                                    draggingId = id
                                    dragOffsetY = 0f
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffsetY += dragAmount
                                    val list = currentIds.toMutableList()
                                    val idx = list.indexOf(id)
                                    if (idx < 0) return@detectVerticalDragGestures
                                    val threshold = rowStridePx * 0.55f
                                    if (dragOffsetY > threshold && idx < list.lastIndex) {
                                        val next = list[idx + 1]
                                        list[idx + 1] = id
                                        list[idx] = next
                                        dragOffsetY -= rowStridePx
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        currentOnReorder(list)
                                    } else if (dragOffsetY < -threshold && idx > 0) {
                                        val prev = list[idx - 1]
                                        list[idx - 1] = id
                                        list[idx] = prev
                                        dragOffsetY += rowStridePx
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        currentOnReorder(list)
                                    }
                                },
                                onDragEnd = {
                                    draggingId = null
                                    dragOffsetY = 0f
                                },
                                onDragCancel = {
                                    draggingId = null
                                    dragOffsetY = 0f
                                },
                            )
                        },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.drag_handle),
                        contentDescription = "Переместить",
                        tint = if (isDragging) Color.White else CustomizeMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = labelOf(id),
                    color = if (hidden) CustomizeMuted.copy(alpha = 0.72f) else Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = if (hidden) FontWeight.Normal else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (hidden) Color.White.copy(alpha = 0.06f) else CustomizePillBg)
                        .clickable { onToggleVisibility(id) }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Icon(
                        painter = painterResource(if (hidden) R.drawable.visibility_off else R.drawable.visibility),
                        contentDescription = if (hidden) "Показать" else "Скрыть",
                        tint = if (hidden) CustomizeMuted else Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (hidden) "Скрыта" else "Показать",
                        color = if (hidden) CustomizeMuted else Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
internal fun AppearanceSwitchRow(
    title: String,
    checked: Boolean,
    accent: Color,
    onToggle: () -> Unit,
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) accent else Color.White.copy(alpha = 0.16f),
        animationSpec = tween(160),
        label = "switch_track",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 16.dp else 2.dp,
        animationSpec = tween(160),
        label = "switch_thumb",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CustomizeCardBg)
            .clickable { onToggle() }
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Text(
            text = title,
            color = if (checked) Color.White else CustomizeMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(22.dp)
                .clip(CircleShape)
                .background(trackColor),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = thumbOffset)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }
}
