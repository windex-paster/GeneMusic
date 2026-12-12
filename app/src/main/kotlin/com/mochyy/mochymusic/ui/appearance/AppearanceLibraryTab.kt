package com.mochyy.mochymusic.ui.appearance

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.R

enum class LibrarySubTab(val id: String, val label: String) {
    TABS("tabs", "Вкладки"),
    FIRST("first", "Первая"),
    COLLECTIONS("collections", "Коллекции"),
    HEADERS("headers", "Шапки"),
}

enum class LibraryTabDef(val id: String, val label: String) {
    PLAYLISTS("playlists", "Плейлисты"),
    ALBUMS("albums", "Альбомы"),
    ARTISTS("artists", "Артисты"),
    DOWNLOADS("downloads", "Скачанное"),
    LOCAL("local", "С телефона"),
    HISTORY("history", "История"),
    ;

    companion object {
        fun byId(id: String): LibraryTabDef? = entries.firstOrNull { it.id == id }
    }
}

enum class LibraryDefaultTabOption(val id: String, val label: String) {
    ALL("ALL", "Всё"),
    PLAYLISTS("PLAYLISTS", "Плейлисты"),
    ALBUMS("ALBUMS", "Альбомы"),
    ARTISTS("ARTISTS", "Артисты"),
    DOWNLOADS("DOWNLOADS", "Скачанное"),
    LOCAL("LOCAL", "С телефона"),
}

enum class LibraryCardSizeOption(val id: String, val label: String) {
    SMALL("SMALL", "Мельче"),
    NORMAL("NORMAL", "Обычные"),
    LARGE("LARGE", "Крупнее"),
}

enum class LibrarySortOption(val id: String, val label: String) {
    RECENT("RECENT", "Недавние"),
    NAME("NAME", "По названию"),
    ARTIST("ARTIST", "По артисту"),
    TRACK_COUNT("TRACK_COUNT", "По числу треков"),
}

enum class LibrarySortCategory(val id: String, val label: String) {
    PLAYLISTS("playlists", "Плейлисты"),
    ALBUMS("albums", "Альбомы"),
    ARTISTS("artists", "Артисты"),
    DOWNLOADS("downloads", "Скачанное"),
    LOCAL("local", "С телефона"),
}

enum class LibraryHeaderStyleOption(val id: String, val label: String) {
    FULL("FULL", "Полная"),
    COMPACT("COMPACT", "Компактная"),
    NONE("NONE", "Скрытая"),
}

fun normalizedLibTabsOrder(raw: String): List<String> {
    val valid = LibraryTabDef.entries.map { it.id }
    val validSet = valid.toSet()
    val parsed = raw.split(',').map { it.trim() }.filter { it in validSet }.distinct()
    return parsed + valid.filter { it !in parsed }
}

fun libHiddenTabsSet(raw: String): Set<String> =
    raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()

fun toggleLibTabVisibility(a: GeneAppearance, tabId: String): GeneAppearance {
    val hidden = libHiddenTabsSet(a.libTabsHidden).toMutableSet()
    if (!hidden.add(tabId)) hidden.remove(tabId)
    return a.copy(libTabsHidden = hidden.joinToString(","))
}

fun librarySortFor(a: GeneAppearance, cat: LibrarySortCategory): String = when (cat) {
    LibrarySortCategory.PLAYLISTS -> a.libSortPlaylists
    LibrarySortCategory.ALBUMS -> a.libSortAlbums
    LibrarySortCategory.ARTISTS -> a.libSortArtists
    LibrarySortCategory.DOWNLOADS -> a.libSortDownloads
    LibrarySortCategory.LOCAL -> a.libSortLocal
}

fun withLibrarySortFor(a: GeneAppearance, cat: LibrarySortCategory, sortId: String): GeneAppearance = when (cat) {
    LibrarySortCategory.PLAYLISTS -> a.copy(libSortPlaylists = sortId, libSort = sortId)
    LibrarySortCategory.ALBUMS -> a.copy(libSortAlbums = sortId, libSort = sortId)
    LibrarySortCategory.ARTISTS -> a.copy(libSortArtists = sortId, libSort = sortId)
    LibrarySortCategory.DOWNLOADS -> a.copy(libSortDownloads = sortId, libSort = sortId)
    LibrarySortCategory.LOCAL -> a.copy(libSortLocal = sortId, libSort = sortId)
}

fun isLibrarySubTabModified(a: GeneAppearance, tab: LibrarySubTab): Boolean {
    val d = GeneAppearance()
    return when (tab) {
        LibrarySubTab.TABS -> normalizedLibTabsOrder(a.libTabsOrder) != normalizedLibTabsOrder(d.libTabsOrder) ||
            libHiddenTabsSet(a.libTabsHidden).isNotEmpty()
        LibrarySubTab.FIRST -> a.libDefaultTab != d.libDefaultTab
        LibrarySubTab.COLLECTIONS -> a.libViewMode != d.libViewMode ||
            a.libCardSize != d.libCardSize ||
            a.libSort != d.libSort ||
            a.libSortPlaylists != d.libSortPlaylists ||
            a.libSortAlbums != d.libSortAlbums ||
            a.libSortArtists != d.libSortArtists ||
            a.libSortDownloads != d.libSortDownloads ||
            a.libSortLocal != d.libSortLocal
        LibrarySubTab.HEADERS -> a.libHeaderStyle != d.libHeaderStyle ||
            a.libHeaderShowStats != d.libHeaderShowStats ||
            a.libHeaderShowSearch != d.libHeaderShowSearch ||
            a.libHeaderShowPlay != d.libHeaderShowPlay ||
            a.libHeaderShowShuffle != d.libHeaderShowShuffle ||
            a.libHeaderShowDownloadAll != d.libHeaderShowDownloadAll
    }
}

fun hasAnyLibraryModified(a: GeneAppearance): Boolean =
    LibrarySubTab.entries.any { isLibrarySubTabModified(a, it) }

fun resetLibraryAppearance(a: GeneAppearance): GeneAppearance {
    val d = GeneAppearance()
    return a.copy(
        libTabsOrder = d.libTabsOrder,
        libTabsHidden = d.libTabsHidden,
        libDefaultTab = d.libDefaultTab,
        libViewMode = d.libViewMode,
        libCardSize = d.libCardSize,
        libSort = d.libSort,
        libSortPlaylists = d.libSortPlaylists,
        libSortAlbums = d.libSortAlbums,
        libSortArtists = d.libSortArtists,
        libSortDownloads = d.libSortDownloads,
        libSortLocal = d.libSortLocal,
        libHeaderStyle = d.libHeaderStyle,
        libHeaderShowStats = d.libHeaderShowStats,
        libHeaderShowSearch = d.libHeaderShowSearch,
        libHeaderShowPlay = d.libHeaderShowPlay,
        libHeaderShowShuffle = d.libHeaderShowShuffle,
        libHeaderShowDownloadAll = d.libHeaderShowDownloadAll,
    )
}

@Composable
fun AppearanceLibraryTab(
    draft: GeneAppearance,
    activeSubTab: LibrarySubTab,
    onSelectSubTab: (LibrarySubTab) -> Unit,
    onUpdateAppearance: (next: GeneAppearance, coalesceKey: String?) -> Unit,
    onRequestReset: () -> Unit,
) {
    val currentDraft by rememberUpdatedState(draft)
    val anyModified = remember(draft) { hasAnyLibraryModified(draft) }
    var sortCategory by remember { mutableStateOf(LibrarySortCategory.PLAYLISTS) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 6.dp),
    ) {
        AppearanceSubTabBar(
            items = LibrarySubTab.entries,
            activeItem = activeSubTab,
            idOf = { it.id },
            labelOf = { it.label },
            isModified = { isLibrarySubTabModified(draft, it) },
            anyModified = anyModified,
            onSelect = onSelectSubTab,
            onReset = onRequestReset,
        )

        AnimatedContent(
            targetState = activeSubTab,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "library_tab_content",
            modifier = Modifier.fillMaxSize(),
        ) { tab ->
            when (tab) {
                LibrarySubTab.TABS -> {
                    val order = remember(draft.libTabsOrder) { normalizedLibTabsOrder(draft.libTabsOrder) }
                    val hidden = remember(draft.libTabsHidden) { libHiddenTabsSet(draft.libTabsHidden) }
                    AppearanceReorderableVisibilityList(
                        ids = order,
                        hiddenIds = hidden,
                        labelOf = { LibraryTabDef.byId(it)?.label ?: it },
                        onReorder = { nextOrder ->
                            onUpdateAppearance(
                                currentDraft.copy(libTabsOrder = nextOrder.joinToString(",")),
                                "lib_tabs_order",
                            )
                        },
                        onToggleVisibility = { id ->
                            onUpdateAppearance(toggleLibTabVisibility(currentDraft, id), null)
                        },
                    )
                }

                LibrarySubTab.FIRST -> {
                    LibraryDefaultTabSelector(
                        selectedId = draft.libDefaultTab,
                        onSelect = { opt ->
                            onUpdateAppearance(currentDraft.copy(libDefaultTab = opt.id), null)
                        },
                    )
                }

                LibrarySubTab.COLLECTIONS -> {
                    LibraryCollectionsPanel(
                        draft = draft,
                        sortCategory = sortCategory,
                        onSelectSortCategory = { sortCategory = it },
                        onUpdateAppearance = onUpdateAppearance,
                    )
                }

                LibrarySubTab.HEADERS -> {
                    LibraryHeadersPanel(
                        draft = draft,
                        onUpdateAppearance = onUpdateAppearance,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LibraryDefaultTabSelector(
    selectedId: String,
    onSelect: (LibraryDefaultTabOption) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            text = "Открывать по умолчанию при входе в Медиатеку",
            color = CustomizeMuted,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            LibraryDefaultTabOption.entries.forEach { opt ->
                val selected = selectedId == opt.id
                SelectableDarkChip(
                    label = opt.label,
                    selected = selected,
                    onClick = { onSelect(opt) },
                )
            }
        }
    }
}

@Composable
private fun LibraryCollectionsPanel(
    draft: GeneAppearance,
    sortCategory: LibrarySortCategory,
    onSelectSortCategory: (LibrarySortCategory) -> Unit,
    onUpdateAppearance: (next: GeneAppearance, coalesceKey: String?) -> Unit,
) {
    val isGrid = draft.libViewMode == "GRID"
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        // 1. View mode: Список / Сетка
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Вид",
                color = CustomizeMuted,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.width(58.dp),
            )
            ViewModeSegmentButton(
                label = "Список",
                iconRes = R.drawable.list,
                selected = !isGrid,
                onClick = { onUpdateAppearance(draft.copy(libViewMode = "LIST"), null) },
                modifier = Modifier.weight(1f),
            )
            ViewModeSegmentButton(
                label = "Сетка",
                iconRes = R.drawable.grid_view,
                selected = isGrid,
                onClick = { onUpdateAppearance(draft.copy(libViewMode = "GRID"), null) },
                modifier = Modifier.weight(1f),
            )
        }

        // 2. Grid card size when GRID active
        AnimatedVisibility(
            visible = isGrid,
            enter = expandVertically(tween(180)) + fadeIn(tween(160)),
            exit = shrinkVertically(tween(150)) + fadeOut(tween(120)),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Карточки",
                    color = CustomizeMuted,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.width(58.dp),
                )
                LibraryCardSizeOption.entries.forEach { sizeOpt ->
                    val sel = draft.libCardSize == sizeOpt.id
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) Color.White else CustomizeCardBg)
                            .clickable { onUpdateAppearance(draft.copy(libCardSize = sizeOpt.id), null) },
                    ) {
                        Text(
                            text = sizeOpt.label,
                            color = if (sel) Color.Black else Color.White.copy(alpha = 0.88f),
                            fontSize = 12.5.sp,
                            fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // 3. Per-category default sorting
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(
                text = "Сортировка по умолчанию",
                color = CustomizeMuted,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
            )
            LazyRow(
                contentPadding = PaddingValues(end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(LibrarySortCategory.entries, key = { it.id }) { cat ->
                    val sel = cat == sortCategory
                    val modified = librarySortFor(draft, cat) != LibrarySortOption.RECENT.id
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (sel) CustomizeCardActiveBg else CustomizeCardBg)
                            .border(
                                width = 1.dp,
                                color = if (sel) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(50),
                            )
                            .clickable { onSelectSortCategory(cat) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = cat.label,
                            color = if (sel) Color.White else CustomizeMuted,
                            fontSize = 12.sp,
                            fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                        )
                        if (modified) {
                            Box(Modifier.size(4.dp).clip(CircleShape).background(CustomizeOrange))
                        }
                    }
                }
            }
            val currentSort = librarySortFor(draft, sortCategory)
            LazyRow(
                contentPadding = PaddingValues(end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                items(LibrarySortOption.entries, key = { it.id }) { sortOpt ->
                    SelectableDarkChip(
                        label = sortOpt.label,
                        selected = currentSort == sortOpt.id,
                        onClick = { onUpdateAppearance(withLibrarySortFor(draft, sortCategory, sortOpt.id), null) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryHeadersPanel(
    draft: GeneAppearance,
    onUpdateAppearance: (next: GeneAppearance, coalesceKey: String?) -> Unit,
) {
    val accent = AppearanceStore.resolvedAccent(LocalGeneAppearance.current, dark = true)
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = "Стиль шапки разделов",
            color = CustomizeMuted,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            LibraryHeaderStyleOption.entries.forEach { opt ->
                val selected = draft.libHeaderStyle == opt.id
                val border by animateColorAsState(
                    targetValue = if (selected) accent else Color.White.copy(alpha = 0.08f),
                    animationSpec = tween(160),
                    label = "hdr_style_border",
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) CustomizeCardActiveBg else CustomizeCardBg)
                        .border(1.2.dp, border, RoundedCornerShape(12.dp))
                        .clickable { onUpdateAppearance(draft.copy(libHeaderStyle = opt.id), null) }
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                ) {
                    HeaderSchematicMini(opt = opt, active = selected, accent = accent)
                    Text(
                        text = opt.label,
                        color = if (selected) Color.White else CustomizeMuted,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }

        Text(
            text = "Элементы в шапке",
            color = CustomizeMuted,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 2.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppearanceSwitchRow(
                title = "Счётчик треков и длительности",
                checked = draft.libHeaderShowStats,
                accent = accent,
                onToggle = { onUpdateAppearance(draft.copy(libHeaderShowStats = !draft.libHeaderShowStats), null) },
            )
            AppearanceSwitchRow(
                title = "Поиск по разделу",
                checked = draft.libHeaderShowSearch,
                accent = accent,
                onToggle = { onUpdateAppearance(draft.copy(libHeaderShowSearch = !draft.libHeaderShowSearch), null) },
            )
            AppearanceSwitchRow(
                title = "Кнопка «Слушать»",
                checked = draft.libHeaderShowPlay,
                accent = accent,
                onToggle = { onUpdateAppearance(draft.copy(libHeaderShowPlay = !draft.libHeaderShowPlay), null) },
            )
            AppearanceSwitchRow(
                title = "Кнопка «Перемешать»",
                checked = draft.libHeaderShowShuffle,
                accent = accent,
                onToggle = { onUpdateAppearance(draft.copy(libHeaderShowShuffle = !draft.libHeaderShowShuffle), null) },
            )
            AppearanceSwitchRow(
                title = "Кнопка «Скачать всё»",
                checked = draft.libHeaderShowDownloadAll,
                accent = accent,
                onToggle = { onUpdateAppearance(draft.copy(libHeaderShowDownloadAll = !draft.libHeaderShowDownloadAll), null) },
            )
        }
    }
}

@Composable
private fun ViewModeSegmentButton(
    label: String,
    iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) Color.White else CustomizeCardBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            tint = if (selected) Color.Black else Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = if (selected) Color.Black else Color.White.copy(alpha = 0.88f),
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun SelectableDarkChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) Color.White else CustomizeCardBg,
        animationSpec = tween(150),
        label = "chip_bg",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(
                width = 0.75.dp,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(50),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = if (selected) Color.Black else Color.White.copy(alpha = 0.90f),
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HeaderSchematicMini(
    opt: LibraryHeaderStyleOption,
    active: Boolean,
    accent: Color,
) {
    val strong = if (active) accent.copy(alpha = 0.48f) else Color.White.copy(alpha = 0.24f)
    val line = Color.White.copy(alpha = if (active) 0.34f else 0.16f)
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .width(44.dp)
            .height(34.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(Color(0xFF101013))
            .border(0.75.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(7.dp))
            .padding(4.dp),
    ) {
        when (opt) {
            LibraryHeaderStyleOption.FULL -> {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(strong))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(Modifier.width(18.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(line))
                        Box(Modifier.width(12.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(line))
                    }
                }
                Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(2.dp)).background(line))
            }
            LibraryHeaderStyleOption.COMPACT -> {
                Box(Modifier.width(24.dp).height(5.dp).clip(RoundedCornerShape(2.dp)).background(strong))
                Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(2.dp)).background(line))
                Box(Modifier.fillMaxWidth(0.7f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(line))
            }
            LibraryHeaderStyleOption.NONE -> {
                Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(2.dp)).background(line))
                Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(2.dp)).background(line))
                Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(2.dp)).background(line))
            }
        }
    }
}
