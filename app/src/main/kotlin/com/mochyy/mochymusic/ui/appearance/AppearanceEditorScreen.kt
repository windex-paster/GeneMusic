package com.mochyy.mochymusic.ui.appearance

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Redo
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mochyy.mochymusic.LocalHideAppChrome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val StudioBg = Color(0xFF0A0A0C)
private val RailBg = Color(0xFF1A1A1D)
private val StudioMuted = Color(0xFF8E8E93)
private val UnsavedDot = Color(0xFFFF8A3D)

@Composable
fun AppearanceEditorScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val hideChrome = LocalHideAppChrome.current
    DisposableEffect(Unit) {
        hideChrome.value = true
        onDispose { hideChrome.value = false }
    }

    val saved = rememberSavedAppearance()
    var draft by remember { mutableStateOf(saved) }
    var syncedInitial by remember { mutableStateOf(false) }
    LaunchedEffect(saved) {
        if (!syncedInitial) {
            draft = saved
            syncedInitial = true
        }
    }

    val undoStack = remember { mutableStateListOf<AppearanceConfig>() }
    val redoStack = remember { mutableStateListOf<AppearanceConfig>() }
    var activeCategory by remember { mutableStateOf(EditorCategory.QUICK) }
    var activePreview by remember { mutableStateOf(PreviewScreenKind.HOME) }
    var previewDark by remember { mutableStateOf(true) }
    var showAllSheet by remember { mutableStateOf(false) }

    val hasUnsaved = draft != saved

    fun applyChange(next: AppearanceConfig) {
        if (next == draft) return
        if (undoStack.size >= 40) undoStack.removeAt(0)
        undoStack.add(draft)
        redoStack.clear()
        draft = next
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        redoStack.add(draft)
        draft = undoStack.removeAt(undoStack.lastIndex)
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        undoStack.add(draft)
        draft = redoStack.removeAt(redoStack.lastIndex)
    }

    val pickImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                val path = withContext(Dispatchers.IO) { AppearanceStore.copyGalleryImage(context, uri) }
                if (path != null) {
                    applyChange(draft.copy(bgStyle = "IMAGE", bgImagePath = path))
                }
            }
        }
    }

    BackHandler {
        if (showAllSheet) {
            showAllSheet = false
        } else {
            navController.navigateUp()
        }
    }

    val effectiveDark = when (draft.themeMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> previewDark
    }
    val lowContrast = remember(draft, effectiveDark) {
        val bg = AppearanceStore.resolvedBackground(draft, effectiveDark)
        val fg = AppearanceStore.resolvedText(draft, effectiveDark)
        AppearanceStore.contrastRatio(bg, fg) < 3.0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(Modifier.fillMaxSize()) {
            // ---- Top studio header: Close | Title + Save status | Done pill ----
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 14.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { navController.navigateUp() },
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Закрыть", tint = Color.White, modifier = Modifier.size(22.dp))
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "Оформление",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        if (hasUnsaved) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(UnsavedDot))
                            Text("Не сохранено", fontSize = 12.sp, color = StudioMuted)
                        } else {
                            Text("Всё сохранено", fontSize = 12.sp, color = StudioMuted)
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (hasUnsaved) Color.White else Color.White.copy(alpha = 0.85f))
                        .clickable {
                            scope.launch {
                                AppearanceStore.save(context, draft)
                                navController.navigateUp()
                            }
                        }
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                ) {
                    Text("Готово", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // ---- Center Live Stage: Left tools rail | Live Phone Preview | Right screen rail ----
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                // Left rail: Undo, Redo, Dark/Light preview, Reset category
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(RailBg)
                        .padding(vertical = 8.dp, horizontal = 5.dp),
                ) {
                    RailIconButton(
                        icon = Icons.Rounded.Undo,
                        active = false,
                        enabled = undoStack.isNotEmpty(),
                        onClick = ::undo,
                    )
                    RailIconButton(
                        icon = Icons.Rounded.Redo,
                        active = false,
                        enabled = redoStack.isNotEmpty(),
                        onClick = ::redo,
                    )
                    RailIconButton(
                        icon = Icons.Rounded.Contrast,
                        active = false,
                        enabled = true,
                        onClick = { previewDark = !previewDark },
                    )
                    RailIconButton(
                        icon = Icons.Rounded.Refresh,
                        active = false,
                        enabled = AppearanceStore.isModified(draft, activeCategory),
                        onClick = { applyChange(AppearanceStore.resetCategory(draft, activeCategory)) },
                    )
                }

                // Live mini-phone mockup
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                ) {
                    AppearancePreviewPhone(
                        config = draft,
                        screen = activePreview,
                        previewDark = previewDark,
                    )
                }

                // Right rail: 8 preview screens
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(RailBg)
                        .padding(vertical = 8.dp, horizontal = 5.dp),
                ) {
                    PreviewScreenKind.entries.forEach { screenKind ->
                        RailIconButton(
                            icon = previewIcon(screenKind),
                            active = activePreview == screenKind,
                            enabled = true,
                            onClick = { activePreview = screenKind },
                        )
                    }
                }
            }

            // ---- Bottom Control Dock ----
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioBg)
                    .padding(top = 6.dp, bottom = 10.dp),
            ) {
                EditorCategoryControls(
                    category = activeCategory,
                    config = draft,
                    onChange = ::applyChange,
                    onResetCategory = { applyChange(AppearanceStore.resetCategory(draft, activeCategory)) },
                    onPickBackgroundImage = { pickImageLauncher.launch("image/*") },
                )

                if (lowContrast) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF281C14))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text(
                            "На этом фоне текст читается плохо",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            "Подправить",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { applyChange(AppearanceStore.fixLowContrast(draft, effectiveDark)) }
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Bottom-most strip: fixed "Все" pill + scrollable category pills
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(RailBg)
                            .clickable { showAllSheet = true }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                    ) {
                        Icon(Icons.Rounded.Apps, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("Все", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.White)
                    }

                    Spacer(Modifier.width(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        EditorCategory.entries.forEach { cat ->
                            val selected = cat == activeCategory
                            val modified = AppearanceStore.isModified(draft, cat)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) Color.White else Color.Transparent)
                                    .clickable {
                                        activeCategory = cat
                                        activePreview = cat.defaultPreview
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                            ) {
                                Icon(
                                    categoryIcon(cat),
                                    contentDescription = null,
                                    tint = if (selected) Color.Black else Color.White.copy(alpha = 0.78f),
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = cat.titleRu,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selected) Color.Black else Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                )
                                if (modified) {
                                    Box(Modifier.size(5.dp).clip(CircleShape).background(UnsavedDot))
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---- Full-screen searchable "Все настройки" overlay ----
        if (showAllSheet) {
            AllSettingsOverlay(
                config = draft,
                onPickCategory = { cat ->
                    activeCategory = cat
                    activePreview = cat.defaultPreview
                    showAllSheet = false
                },
                onResetAll = {
                    applyChange(AppearanceConfig.Default)
                    showAllSheet = false
                },
                onClose = { showAllSheet = false },
            )
        }
    }
}

@Composable
private fun AllSettingsOverlay(
    config: AppearanceConfig,
    onPickCategory: (EditorCategory) -> Unit,
    onResetAll: () -> Unit,
    onClose: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val modifiedList = remember(config) {
        EditorCategory.entries.filter { AppearanceStore.isModified(config, it) }
    }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) EditorCategory.entries
        else EditorCategory.entries.filter {
            it.titleRu.lowercase().contains(q) ||
                it.descRu.lowercase().contains(q) ||
                it.groupRu.lowercase().contains(q)
        }
    }
    val grouped = remember(filtered) { filtered.groupBy { it.groupRu } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg.copy(alpha = 0.98f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Все настройки", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(RailBg)
                    .clickable(onClick = onClose),
            ) {
                Icon(Icons.Rounded.Close, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = StudioMuted) },
            placeholder = { Text("Найти: кнопки, обложки, шрифт...", color = StudioMuted, fontSize = 14.sp) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = RailBg,
                unfocusedContainerColor = RailBg,
                focusedBorderColor = Color.White.copy(alpha = 0.25f),
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        if (modifiedList.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(UnsavedDot))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Изменено: ${modifiedList.joinToString(", ") { it.titleRu }}",
                        fontSize = 12.5.sp,
                        color = StudioMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Сбросить всё",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.clickable(onClick = onResetAll).padding(4.dp),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f),
        ) {
            grouped.forEach { (groupTitle, categories) ->
                item(key = "hdr_$groupTitle") {
                    Text(
                        text = groupTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StudioMuted,
                        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp, start = 4.dp),
                    )
                }
                items(categories, key = { it.id }) { cat ->
                    val modified = AppearanceStore.isModified(config, cat)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(RailBg)
                            .clickable { onPickCategory(cat) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Icon(categoryIcon(cat), null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(cat.titleRu, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                if (modified) {
                                    Box(Modifier.size(6.dp).clip(CircleShape).background(UnsavedDot))
                                }
                            }
                            Text(cat.descRu, fontSize = 12.sp, color = StudioMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.Rounded.ChevronRight, null, tint = StudioMuted, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RailIconButton(
    icon: ImageVector,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (active) Color.White else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = when {
                active -> Color.Black
                enabled -> Color.White.copy(alpha = 0.85f)
                else -> Color.White.copy(alpha = 0.25f)
            },
            modifier = Modifier.size(18.dp),
        )
    }
}

private fun previewIcon(kind: PreviewScreenKind): ImageVector = when (kind) {
    PreviewScreenKind.HOME -> Icons.Rounded.Home
    PreviewScreenKind.SEARCH -> Icons.Rounded.Search
    PreviewScreenKind.LIBRARY -> Icons.Rounded.LibraryMusic
    PreviewScreenKind.PLAYLIST -> Icons.Rounded.FavoriteBorder
    PreviewScreenKind.PROFILE -> Icons.Rounded.Person
    PreviewScreenKind.PLAYER -> Icons.Rounded.PlayCircleOutline
    PreviewScreenKind.LYRICS -> Icons.Rounded.Lyrics
    PreviewScreenKind.SHOWCASE -> Icons.Rounded.Dashboard
}

private fun categoryIcon(cat: EditorCategory): ImageVector = when (cat) {
    EditorCategory.QUICK -> Icons.Rounded.Bolt
    EditorCategory.COLOR -> Icons.Rounded.Palette
    EditorCategory.FONT -> Icons.Rounded.TextFields
    EditorCategory.BACKGROUND -> Icons.Rounded.Wallpaper
    EditorCategory.AURA -> Icons.Rounded.AutoAwesome
    EditorCategory.SHAPE -> Icons.Rounded.RoundedCorner
    EditorCategory.SIZES -> Icons.Rounded.FormatSize
    EditorCategory.HOME -> Icons.Rounded.Home
    EditorCategory.LIBRARY -> Icons.Rounded.LibraryMusic
    EditorCategory.MINI_PLAYER -> Icons.Rounded.ViewStream
    EditorCategory.PLAYER -> Icons.Rounded.PlayCircleOutline
    EditorCategory.LYRICS -> Icons.Rounded.Lyrics
    EditorCategory.NAVIGATION -> Icons.Rounded.Navigation
    EditorCategory.MATERIAL -> Icons.Rounded.Layers
    EditorCategory.COMPONENTS -> Icons.Rounded.Tune
    EditorCategory.MOTION -> Icons.Rounded.Speed
    EditorCategory.PRESS -> Icons.Rounded.TouchApp
    EditorCategory.ATMOSPHERE -> Icons.Rounded.Air
}
