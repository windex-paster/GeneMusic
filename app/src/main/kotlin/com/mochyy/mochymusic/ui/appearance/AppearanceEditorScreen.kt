package com.mochyy.mochymusic.ui.appearance

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AppearanceEditorScreen(
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val saved = rememberSavedAppearance()
    val userThemes = rememberSavedUserThemes()

    var draft by remember(saved) { mutableStateOf(saved) }
    val undoStack = remember { mutableStateListOf<GeneAppearance>() }
    val redoStack = remember { mutableStateListOf<GeneAppearance>() }

    var activeCategory by remember { mutableStateOf(AppearanceCategory.QUICK) }
    var activeScreen by remember { mutableStateOf(PreviewScreen.HOME) }
    var previewDark by remember(draft.themeMode) { mutableStateOf(draft.themeMode != "LIGHT") }
    var hintText by remember { mutableStateOf<String?>(AppearanceCategory.QUICK.hint) }

    var showAllSettings by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showExitSheet by remember { mutableStateOf(false) }
    var showSaveThemeDialog by remember { mutableStateOf(false) }

    // Safe-revert state when applying a full theme preset (video 1476s)
    var safeRevertPrevious by remember { mutableStateOf<GeneAppearance?>(null) }
    var safeRevertSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(safeRevertPrevious, safeRevertSeconds) {
        if (safeRevertPrevious != null && safeRevertSeconds > 0) {
            delay(1000L)
            if (safeRevertSeconds <= 1) {
                draft = safeRevertPrevious ?: draft
                safeRevertPrevious = null
                safeRevertSeconds = 0
            } else {
                safeRevertSeconds -= 1
            }
        }
    }

    val isDirty = draft != saved
    val modifiedSet = remember(draft) { AppearanceStore.modifiedCategories(draft) }
    val categoryListState = rememberLazyListState()

    fun commitDraft(next: GeneAppearance) {
        if (next == draft) return
        undoStack.add(draft)
        if (undoStack.size > 40) undoStack.removeAt(0)
        redoStack.clear()
        draft = next
        if (next.themeMode == "LIGHT") previewDark = false
        else if (next.themeMode == "DARK") previewDark = true
    }

    fun selectCategory(cat: AppearanceCategory) {
        activeCategory = cat
        activeScreen = cat.defaultPreview
        hintText = cat.hint
        val idx = AppearanceCategory.entries.indexOf(cat)
        if (idx >= 0) {
            scope.launch { categoryListState.animateScrollToItem(idx) }
        }
    }

    // Image & Font pickers
    var pendingImageTag by remember { mutableStateOf("bg") }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val savedPath = AppearanceStore.copyPickedImage(context, uri, pendingImageTag)
            if (savedPath != null) {
                commitDraft(
                    when (pendingImageTag) {
                        "player_bg" -> draft.copy(playerCustomBackdropPath = savedPath, playerBackdrop = "COVER")
                        "cover_frame" -> draft.copy(playerCoverFrameImagePath = savedPath, playerCoverFrame = "CUSTOM")
                        "texture" -> draft.copy(textureImagePath = savedPath, textureKind = "CUSTOM")
                        "header_bg" -> draft.copy(playlistHeaderBg = "CUSTOM")
                        else -> draft.copy(bgImagePath = savedPath, bgStyle = "IMAGE")
                    },
                )
            }
        }
    }

    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val imported = AppearanceFonts.importCustomFont(context, uri)
            if (imported != null) {
                commitDraft(
                    draft.copy(
                        customFontPath = imported.first,
                        customFontName = imported.second,
                        headingFont = "custom",
                        bodyFont = "custom",
                    ),
                )
            }
        }
    }

    fun requestExit() {
        if (isDirty) showExitSheet = true else onClose()
    }

    BackHandler {
        when {
            showAllSettings -> showAllSettings = false
            showResetDialog -> showResetDialog = false
            showExitSheet -> showExitSheet = false
            showSaveThemeDialog -> showSaveThemeDialog = false
            else -> requestExit()
        }
    }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0E)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topInset, bottom = bottomInset),
        ) {
            // 1. TOP BAR (× | Оформление + status | Готово)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(EditorCardBg)
                        .clickable { requestExit() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Close, "Закрыть", tint = Color.White, modifier = Modifier.size(19.dp))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Оформление", color = Color.White, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (isDirty) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(EditorOrangeDot))
                            Text("Не сохранено", color = EditorOrangeDot, fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
                        } else {
                            Text("Всё сохранено", color = Color.White.copy(alpha = 0.52f), fontSize = 10.5.sp)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .clickable {
                            scope.launch {
                                AppearanceStore.save(context, draft)
                                onClose()
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text("Готово", color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            // 2. PREVIEW STAGE (Left Action Rail + Live Phone + Right 8-Screen Rail)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Left rail: Undo, Redo, Dark/Light preview, Reset
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(42.dp),
                ) {
                    RailIconButton(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        enabled = undoStack.isNotEmpty(),
                        onClick = {
                            if (undoStack.isNotEmpty()) {
                                redoStack.add(draft)
                                draft = undoStack.removeAt(undoStack.lastIndex)
                            }
                        },
                    )
                    RailIconButton(
                        icon = Icons.AutoMirrored.Rounded.Redo,
                        enabled = redoStack.isNotEmpty(),
                        onClick = {
                            if (redoStack.isNotEmpty()) {
                                undoStack.add(draft)
                                draft = redoStack.removeAt(redoStack.lastIndex)
                            }
                        },
                    )
                    RailIconButton(
                        icon = Icons.Rounded.Contrast,
                        active = !previewDark,
                        onClick = { previewDark = !previewDark },
                    )
                    RailIconButton(
                        icon = Icons.Rounded.RestartAlt,
                        enabled = draft != GeneAppearance(),
                        onClick = { showResetDialog = true },
                    )
                }

                // Live Phone Preview
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AppearancePreviewPhone(
                        appearance = draft,
                        screen = activeScreen,
                        previewDark = previewDark,
                        hintText = hintText,
                        onDismissHint = { hintText = null },
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(0.49f, matchHeightConstraintsFirst = true),
                    )
                }

                // Right rail: all 8 Preview Screens
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(42.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    val screenIcons: List<Pair<PreviewScreen, ImageVector>> = listOf(
                        PreviewScreen.HOME to Icons.Rounded.Home,
                        PreviewScreen.SEARCH to Icons.Rounded.Search,
                        PreviewScreen.LIBRARY to Icons.Rounded.LibraryMusic,
                        PreviewScreen.LIKED to Icons.Rounded.Favorite,
                        PreviewScreen.PROFILE to Icons.Rounded.Person,
                        PreviewScreen.PLAYER to Icons.Rounded.PlayCircle,
                        PreviewScreen.LYRICS to Icons.Rounded.Lyrics,
                        PreviewScreen.SHOWCASE to Icons.Rounded.GridView,
                    )
                    screenIcons.forEach { (scr, icon) ->
                        RailIconButton(
                            icon = icon,
                            active = activeScreen == scr,
                            sizeDp = 34,
                            onClick = { activeScreen = scr },
                        )
                    }
                }
            }

            // 3. SAFE-REVERT COUNTDOWN BAR (video 1476s)
            AnimatedVisibility(visible = safeRevertPrevious != null, enter = fadeIn(), exit = fadeOut()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1F1F28))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier.size(26.dp).clip(CircleShape).background(EditorOrangeDot),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("$safeRevertSeconds", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Оставить эту тему? Через $safeRevertSeconds с вернётся прежняя",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .clickable {
                                safeRevertPrevious = null
                                safeRevertSeconds = 0
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text("Оставить", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(EditorChipBg)
                            .clickable {
                                draft = safeRevertPrevious ?: draft
                                safeRevertPrevious = null
                                safeRevertSeconds = 0
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text("Вернуть", color = Color.White, fontSize = 11.sp)
                    }
                }
            }

            // 4. CONTROL PANEL CARD
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .background(Color(0xFF111116))
                    .border(0.8.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .padding(top = 12.dp, bottom = 6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(214.dp)
                        .padding(horizontal = 14.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    val catIndex = AppearanceCategory.entries.indexOf(activeCategory)
                    if (catIndex < 15) {
                        PrimaryAppearanceControls(
                            category = activeCategory,
                            appearance = draft,
                            previewDark = previewDark,
                            onChange = { commitDraft(it) },
                            onPickImage = { tag ->
                                pendingImageTag = tag
                                imagePicker.launch("image/*")
                            },
                            onPickCustomFont = { fontPicker.launch("*/*") },
                        )
                    } else {
                        AtmosphereAppearanceControls(
                            category = activeCategory,
                            appearance = draft,
                            userThemes = userThemes,
                            onChange = { commitDraft(it) },
                            onApplyThemeWithSafeRevert = { theme ->
                                safeRevertPrevious = draft
                                safeRevertSeconds = 6
                                commitDraft(theme.appearance)
                            },
                            onRequestSaveTheme = { showSaveThemeDialog = true },
                            onDeleteUserTheme = { id ->
                                scope.launch { AppearanceStore.deleteUserTheme(context, id, userThemes) }
                            },
                            onPickImage = { tag ->
                                pendingImageTag = tag
                                imagePicker.launch("image/*")
                            },
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // 5. BOTTOM CATEGORY STRIP (Fixed "⊞ Все" + ALL 30 CATEGORIES)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 6.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Fixed "⊞ Все" button
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                            .clickable { showAllSettings = true }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Apps, null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Text("Все", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    LazyRow(
                        state = categoryListState,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(end = 12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        items(AppearanceCategory.entries, key = { it.id }) { cat ->
                            val sel = cat == activeCategory
                            val mod = cat in modifiedSet
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (sel) Color.White else EditorCardBg)
                                    .border(0.7.dp, if (sel) Color.White else EditorBorder, RoundedCornerShape(14.dp))
                                    .clickable { selectCategory(cat) }
                                    .padding(horizontal = 11.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Text(cat.iconGlyph, fontSize = 12.sp, color = if (sel) Color.Black else Color.White)
                                Text(
                                    cat.label,
                                    color = if (sel) Color.Black else Color.White.copy(alpha = 0.86f),
                                    fontSize = 12.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                )
                                if (mod) {
                                    Box(Modifier.size(5.5.dp).clip(CircleShape).background(EditorOrangeDot))
                                }
                            }
                        }
                    }
                }
            }
        }

        // OVERLAY 1: Searchable "Все настройки" sheet
        if (showAllSettings) {
            AllSettingsOverlay(
                modifiedSet = modifiedSet,
                onSelectCategory = { cat ->
                    showAllSettings = false
                    selectCategory(cat)
                },
                onResetAll = {
                    showAllSettings = false
                    showResetDialog = true
                },
                onDismiss = { showAllSettings = false },
            )
        }

        // OVERLAY 2: Reset confirmation dialog (video 672s)
        if (showResetDialog) {
            EditorModalCard(
                title = "Сбросить всё оформление?",
                message = "Цвета, шрифты, фоны и раскладка станут как в Gene. Сохранённые темы останутся, а стрелка «Отменить» слева вернёт всё назад.",
                primaryLabel = "Сбросить",
                secondaryLabel = "Не надо",
                onPrimary = {
                    commitDraft(GeneAppearance())
                    showResetDialog = false
                },
                onSecondary = { showResetDialog = false },
            )
        }

        // OVERLAY 3: Unsaved exit confirmation sheet (video 1488s)
        if (showExitSheet) {
            EditorModalCard(
                title = "Сохранить оформление?",
                message = "Без «Готово» правки этого раза не сохранятся.",
                primaryLabel = "Сохранить",
                secondaryLabel = "Выйти без изменений",
                onPrimary = {
                    scope.launch {
                        AppearanceStore.save(context, draft)
                        showExitSheet = false
                        onClose()
                    }
                },
                onSecondary = {
                    showExitSheet = false
                    onClose()
                },
            )
        }

        // OVERLAY 4: Save custom theme dialog
        if (showSaveThemeDialog) {
            SaveThemeNameDialog(
                onSave = { name ->
                    scope.launch {
                        AppearanceStore.saveUserTheme(context, name, draft, userThemes)
                        showSaveThemeDialog = false
                    }
                },
                onDismiss = { showSaveThemeDialog = false },
            )
        }
    }
}

@Composable
private fun RailIconButton(
    icon: ImageVector,
    enabled: Boolean = true,
    active: Boolean = false,
    sizeDp: Int = 36,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(if (active) Color.White else EditorCardBg)
            .border(0.7.dp, if (active) Color.White else EditorBorder, CircleShape)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = when {
                active -> Color.Black
                enabled -> Color.White.copy(alpha = 0.88f)
                else -> Color.White.copy(alpha = 0.25f)
            },
            modifier = Modifier.size((sizeDp * 0.50f).dp),
        )
    }
}

@Composable
private fun AllSettingsOverlay(
    modifiedSet: Set<AppearanceCategory>,
    onSelectCategory: (AppearanceCategory) -> Unit,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) AppearanceCategory.entries
        else AppearanceCategory.entries.filter {
            it.label.lowercase().contains(q) || it.hint.lowercase().contains(q)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD908080C))
            .clickable { onDismiss() },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color(0xFF14141A))
                .clickable(enabled = false) {}
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Все настройки (${AppearanceCategory.entries.size})", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Rounded.Close, null, tint = Color.White, modifier = Modifier.size(22.dp).clickable { onDismiss() })
            }

            // Search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(EditorCardBg)
                    .border(0.8.dp, EditorBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Search, null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text("Найти: кнопки, обложки, шрифт, снег...", color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                        cursorBrush = SolidColor(Color.White),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (modifiedSet.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x22FF8A2B))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("• Изменено разделов: ${modifiedSet.size}", color = EditorOrangeDot, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(
                        "Сбросить всё",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onResetAll() },
                    )
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                items(filtered, key = { it.id }) { cat ->
                    val mod = cat in modifiedSet
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(EditorCardBg)
                            .clickable { onSelectCategory(cat) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(EditorChipBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(cat.iconGlyph, fontSize = 15.sp, color = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(cat.label, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                                if (mod) Box(Modifier.size(6.dp).clip(CircleShape).background(EditorOrangeDot))
                            }
                            Text(cat.hint, color = Color.White.copy(alpha = 0.56f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorModalCard(
    title: String,
    message: String,
    primaryLabel: String,
    secondaryLabel: String,
    onPrimary: () -> Unit,
    onSecondary: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB3000000))
            .clickable { onSecondary() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF1A1A22))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
                .clickable(enabled = false) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(message, color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .clickable { onPrimary() }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(primaryLabel, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(EditorChipBg)
                    .clickable { onSecondary() }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(secondaryLabel, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun SaveThemeNameDialog(
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB3000000))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF1A1A22))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
                .clickable(enabled = false) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Сохранить тему", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(EditorCardBg)
                    .border(0.8.dp, EditorBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                if (name.isEmpty()) Text("Название темы (например, Зимняя ночь)", color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp)
                BasicTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 13.5.sp),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(EditorChipBg).clickable { onDismiss() }.padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Отмена", color = Color.White, fontSize = 13.sp) }
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Color.White).clickable { onSave(name) }.padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Сохранить", color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}
