package com.mochyy.mochymusic.ui.appearance

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.navigation.NavHostController
import com.mochyy.mochymusic.constants.ShowLyricsKey
import com.mochyy.mochymusic.ui.component.BottomSheetState
import com.mochyy.mochymusic.ui.screens.Screens
import com.mochyy.mochymusic.utils.dataStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val EditorBg = Color(0xFF0D0D0E)
private val EditorPillBg = Color(0xFF1D1D1F)
private val EditorDivider = Color(0xFF232326)
private val EditorRailDivider = Color(0xFF303034)
private val EditorMuted = Color(0xFF8E8E93)
private val EditorOrange = Color(0xFFE85A2A)
private val SheetBg = Color(0xFF121214)
private val SheetSearchBg = Color(0xFF222225)

/**
 * Wraps the real live GeneMusic app root so that when [AppearanceEditorController.isOpen] is true,
 * the live interactive app scales smoothly into the center rounded viewport without tearing down
 * NavHost, playback, or scroll state — allowing full remote-control usage while editing!
 */
@Composable
fun AppearanceEditorHost(
    isOpen: Boolean,
    navController: NavHostController,
    currentRoute: String?,
    playerBottomSheetState: BottomSheetState,
    savedAppearance: GeneAppearance,
    isDarkNow: Boolean,
    appContent: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var draft by remember(savedAppearance, isOpen) {
        mutableStateOf(AppearanceEditorController.liveDraft ?: savedAppearance)
    }
    val undoStack = remember { mutableStateListOf<GeneAppearance>() }
    val redoStack = remember { mutableStateListOf<GeneAppearance>() }
    var lastUndoKey by remember { mutableStateOf<String?>(null) }
    var lastUndoTimeMs by remember { mutableStateOf(0L) }
    var activeCategory by remember { mutableStateOf(AppearanceCategory.QUICK) }
    var quickTool by remember { mutableStateOf<QuickSubTool?>(null) }
    var quickScreenSampleTarget by remember { mutableStateOf<ColorToken?>(null) }
    var activeColorSub by remember { mutableStateOf(ColorSubCategory.SURFACES) }
    var editingColorToken by remember { mutableStateOf<ColorToken?>(null) }
    var activeFontRole by remember { mutableStateOf(FontTargetRole.HEADING) }
    var activeFontParam by remember { mutableStateOf(FontSubParam.FONT) }
    var activeSizeCategory by remember { mutableStateOf(SizeCategory.TEXT) }
    var activeHomeSubTab by remember { mutableStateOf(HomeSubTab.SECTIONS) }
    var activeLibrarySubTab by remember { mutableStateOf(LibrarySubTab.TABS) }
    var inspectorActive by remember { mutableStateOf(false) }
    var highlightedToken by remember { mutableStateOf<ColorToken?>(null) }
    var inspectorBanner by remember { mutableStateOf<String?>(null) }
    var activeScreen by remember { mutableStateOf(PreviewScreen.HOME) }
    var showAllSettings by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showHomeResetDialog by remember { mutableStateOf(false) }
    var showLibraryResetDialog by remember { mutableStateOf(false) }
    var showExitSheet by remember { mutableStateOf(false) }
    var comparingOriginal by remember { mutableStateOf(false) }
    var hostTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var viewportBoundsInRoot by remember { mutableStateOf(Rect.Zero) }

    val categoryListState = rememberLazyListState()

    LaunchedEffect(inspectorBanner) {
        if (inspectorBanner != null) {
            delay(1800)
            inspectorBanner = null
        }
    }

    // Sync activeScreen indicator with real app state while open
    LaunchedEffect(
        isOpen,
        currentRoute,
        playerBottomSheetState.isExpanded,
        AppearanceEditorController.lyricsPageOpen,
        AppearanceEditorController.showShowcaseOverlay,
    ) {
        if (!isOpen) return@LaunchedEffect
        activeScreen = when {
            AppearanceEditorController.showShowcaseOverlay -> PreviewScreen.SHOWCASE
            playerBottomSheetState.isExpanded && AppearanceEditorController.lyricsPageOpen -> PreviewScreen.LYRICS
            playerBottomSheetState.isExpanded -> PreviewScreen.PLAYER
            currentRoute == Screens.Search.route || currentRoute?.startsWith("search") == true -> PreviewScreen.SEARCH
            currentRoute == Screens.Library.route -> PreviewScreen.LIBRARY
            currentRoute?.startsWith("auto_playlist") == true -> PreviewScreen.LIKED
            currentRoute == Screens.Settings.route || currentRoute?.contains("settings") == true -> PreviewScreen.PROFILE
            else -> PreviewScreen.HOME
        }
    }

    // When opening editor from Settings, pop back to Home inside the live viewport so the user sees the app immediately
    LaunchedEffect(isOpen) {
        if (isOpen) {
            draft = savedAppearance
            AppearanceEditorController.liveDraft = savedAppearance
            undoStack.clear()
            redoStack.clear()
            editingColorToken = null
            quickTool = null
            quickScreenSampleTarget = null
            activeFontParam = FontSubParam.FONT
            activeSizeCategory = SizeCategory.TEXT
            activeHomeSubTab = HomeSubTab.SECTIONS
            activeLibrarySubTab = LibrarySubTab.TABS
            inspectorActive = false
            highlightedToken = null
            inspectorBanner = null
            showAllSettings = false
            showResetDialog = false
            showHomeResetDialog = false
            showLibraryResetDialog = false
            showExitSheet = false
        } else {
            ColorInspectorRegistry.clear()
        }
    }

    LaunchedEffect(activeCategory, activeHomeSubTab, activeLibrarySubTab) {
        AppearanceEditorController.activeCategory = activeCategory
        AppearanceEditorController.homeSubTabId = activeHomeSubTab.id
        AppearanceEditorController.librarySubTabId = activeLibrarySubTab.id
    }

    val isDirty = draft != savedAppearance
    val modifiedSet = remember(draft) { AppearanceStore.modifiedCategories(draft) }

    fun updateDraft(next: GeneAppearance, coalesceKey: String? = null) {
        if (next == draft) return
        val now = android.os.SystemClock.elapsedRealtime()
        val sameBurst = coalesceKey != null && coalesceKey == lastUndoKey && (now - lastUndoTimeMs) < 450L && undoStack.isNotEmpty()
        if (!sameBurst) {
            undoStack.add(draft)
            if (undoStack.size > 40) undoStack.removeAt(0)
        }
        lastUndoKey = coalesceKey
        lastUndoTimeMs = now
        redoStack.clear()
        draft = next
        AppearanceEditorController.liveDraft = next
    }

    LaunchedEffect(isOpen) {
        AppearanceEditorController.onLiveDraftMutate = if (isOpen) {
            { next, key -> updateDraft(next, coalesceKey = key) }
        } else {
            null
        }
    }

    fun switchLiveScreen(target: PreviewScreen) {
        activeScreen = target
        if (target == PreviewScreen.SHOWCASE) {
            AppearanceEditorController.showShowcaseOverlay = true
            return
        }
        AppearanceEditorController.showShowcaseOverlay = false
        when (target) {
            PreviewScreen.HOME -> {
                if (playerBottomSheetState.isExpanded) playerBottomSheetState.collapseSoft()
                navController.navigate(Screens.Home.route) { launchSingleTop = true }
            }
            PreviewScreen.SEARCH -> {
                if (playerBottomSheetState.isExpanded) playerBottomSheetState.collapseSoft()
                navController.navigate(Screens.Search.route) { launchSingleTop = true }
            }
            PreviewScreen.LIBRARY -> {
                if (playerBottomSheetState.isExpanded) playerBottomSheetState.collapseSoft()
                navController.navigate(Screens.Library.route) { launchSingleTop = true }
            }
            PreviewScreen.LIKED -> {
                if (playerBottomSheetState.isExpanded) playerBottomSheetState.collapseSoft()
                navController.navigate("auto_playlist/liked") { launchSingleTop = true }
            }
            PreviewScreen.PROFILE -> {
                if (playerBottomSheetState.isExpanded) playerBottomSheetState.collapseSoft()
                navController.navigate(Screens.Settings.route) { launchSingleTop = true }
            }
            PreviewScreen.PLAYER -> {
                AppearanceEditorController.requestPlayerLyrics(false)
                if (!playerBottomSheetState.isDismissed) {
                    playerBottomSheetState.expandSoft()
                }
            }
            PreviewScreen.LYRICS -> {
                AppearanceEditorController.requestPlayerLyrics(true)
                if (!playerBottomSheetState.isDismissed) {
                    playerBottomSheetState.expandSoft()
                }
            }
            PreviewScreen.SHOWCASE -> Unit
        }
    }

    fun selectCategory(cat: AppearanceCategory) {
        activeCategory = cat
        if (cat != AppearanceCategory.COLOR) {
            editingColorToken = null
        }
        if (cat != AppearanceCategory.QUICK) {
            quickTool = null
            quickScreenSampleTarget = null
        }
        if (cat != AppearanceCategory.COLOR && cat != AppearanceCategory.QUICK) {
            inspectorActive = false
        }
        val idx = AppearanceCategory.entries.indexOf(cat)
        if (idx >= 0) {
            scope.launch { categoryListState.animateScrollToItem(idx) }
        }
        when (cat) {
            AppearanceCategory.HOME -> if (activeScreen != PreviewScreen.HOME) switchLiveScreen(PreviewScreen.HOME)
            AppearanceCategory.LIBRARY -> if (activeScreen != PreviewScreen.LIBRARY) switchLiveScreen(PreviewScreen.LIBRARY)
            else -> Unit
        }
    }

    fun requestClose() {
        if (isDirty) showExitSheet = true else AppearanceEditorController.close()
    }

    if (isOpen) {
        BackHandler {
            when {
                inspectorActive -> {
                    inspectorActive = false
                    quickScreenSampleTarget = null
                }
                quickTool != null -> quickTool = null
                editingColorToken != null -> editingColorToken = null
                showAllSettings -> showAllSettings = false
                showHomeResetDialog -> showHomeResetDialog = false
                showLibraryResetDialog -> showLibraryResetDialog = false
                showResetDialog -> showResetDialog = false
                showExitSheet -> showExitSheet = false
                else -> requestClose()
            }
        }
    }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val isQuickFullColorPicker = activeCategory == AppearanceCategory.QUICK &&
        (quickTool == QuickSubTool.BG || quickTool == QuickSubTool.TEXT || quickTool == QuickSubTool.ACCENT)
    val hideCategoryStrip = isQuickFullColorPicker

    val targetPanelHeight = when {
        isQuickFullColorPicker -> 304.dp
        activeCategory == AppearanceCategory.QUICK && quickTool == QuickSubTool.FONT -> 168.dp
        activeCategory == AppearanceCategory.QUICK -> 112.dp
        activeCategory == AppearanceCategory.COLOR && editingColorToken != null -> 196.dp
        activeCategory == AppearanceCategory.COLOR -> 134.dp
        activeCategory == AppearanceCategory.FONT && activeFontParam == FontSubParam.FONT -> 228.dp
        activeCategory == AppearanceCategory.FONT -> 186.dp
        activeCategory == AppearanceCategory.SIZES -> 152.dp
        activeCategory == AppearanceCategory.HOME && activeHomeSubTab == HomeSubTab.SECTIONS -> 244.dp
        activeCategory == AppearanceCategory.HOME -> 176.dp
        activeCategory == AppearanceCategory.LIBRARY && activeLibrarySubTab == LibrarySubTab.TABS -> 236.dp
        activeCategory == AppearanceCategory.LIBRARY && activeLibrarySubTab == LibrarySubTab.FIRST -> 164.dp
        activeCategory == AppearanceCategory.LIBRARY -> 252.dp
        else -> 112.dp
    }
    val animPanelHeight by animateDpAsState(
        targetValue = targetPanelHeight,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow),
        label = "editor_panel_h",
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(EditorBg)
            .onGloballyPositioned { hostTopLeftInRoot = it.positionInRoot() },
    ) {
        val fullW = maxWidth
        val fullH = maxHeight

        // Exact viewport band between TopBar and Bottom (active panel slot + optional Category bar)
        val topChromeH = topInset + 72.dp
        val categoryBarH = if (hideCategoryStrip) 0.dp else 66.dp
        val bottomChromeH = bottomInset + animPanelHeight + categoryBarH
        val sideChromeW = 70.dp // 10dp margin + 48dp rail + 12dp gap
        val availW = (fullW - sideChromeW * 2).coerceAtLeast(140.dp)
        val availH = (fullH - topChromeH - bottomChromeH).coerceAtLeast(180.dp)

        val targetScale = if (isOpen) {
            minOf(availW / fullW, availH / fullH).coerceIn(0.38f, 0.72f)
        } else 1f
        val targetCenterY = if (isOpen) topChromeH + availH / 2f else fullH / 2f

        val animScale by animateFloatAsState(
            targetValue = targetScale,
            animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow),
            label = "editor_viewport_scale",
        )
        val animTransY by animateFloatAsState(
            targetValue = with(density) { (targetCenterY - fullH / 2f).toPx() },
            animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow),
            label = "editor_viewport_ty",
        )

        // 1. REAL LIVE INTERACTIVE APP (always in the exact same tree slot!)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = animScale
                    scaleY = animScale
                    translationY = animTransY
                    if (animScale < 0.995f) {
                        shape = RoundedCornerShape((30f / animScale).dp)
                        clip = true
                    } else {
                        shape = RectangleShape
                        clip = false
                    }
                }
                .onGloballyPositioned {
                    if (isOpen && it.isAttached) viewportBoundsInRoot = it.boundsInRoot()
                },
        ) {
            val activeTextScale = (if (isOpen && !comparingOriginal) draft.textScale else savedAppearance.textScale).coerceIn(0.85f, 1.30f)
            androidx.compose.runtime.CompositionLocalProvider(
                LocalDensity provides androidx.compose.ui.unit.Density(
                    density = density.density,
                    fontScale = density.fontScale * activeTextScale,
                ),
            ) {
                appContent()

                // Optional Showcase (Витрина) overlay inside the live viewport when 8th right-rail icon is tapped
                if (isOpen && AppearanceEditorController.showShowcaseOverlay) {
                    LiveShowcaseViewportOverlay(
                        dark = isDarkNow,
                        appearance = draft,
                    )
                }
            }
        }

        // 2. EDITOR CHROME (only when open — Part 1 exact pixel copy!)
        if (isOpen) {
            // TOP BAR: × | Оформление + status | white pill Готово
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = topInset + 6.dp, start = 14.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { requestClose() },
                    contentAlignment = Alignment.Center,
                ) {
                    EditorCloseIcon(Color.White, size = 22.dp)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Оформление",
                        color = Color.White,
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (isDirty) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(EditorOrange),
                            )
                            Text("Не сохранено", color = EditorMuted, fontSize = 12.5.sp, lineHeight = 15.sp)
                        } else {
                            Text("Всё сохранено", color = EditorMuted, fontSize = 12.5.sp, lineHeight = 15.sp)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .clickable {
                            scope.launch {
                                AppearanceStore.save(context, draft)
                                AppearanceEditorController.close()
                            }
                        }
                        .padding(horizontal = 22.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Готово",
                        color = Color.Black,
                        fontSize = 15.5.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            // LEFT VERTICAL CAPSULE PILL (Undo, Redo | Contrast | Reset)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = topChromeH, bottom = bottomChromeH, start = 10.dp)
                    .fillMaxHeight(),
                contentAlignment = Alignment.CenterStart,
            ) {
                Column(
                    modifier = Modifier
                        .width(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(EditorPillBg)
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RailTapSlot(
                        enabled = undoStack.isNotEmpty(),
                        onClick = {
                            if (undoStack.isNotEmpty()) {
                                redoStack.add(draft)
                                draft = undoStack.removeAt(undoStack.lastIndex)
                                AppearanceEditorController.liveDraft = draft
                            }
                        },
                    ) {
                        EditorUndoIcon(if (undoStack.isNotEmpty()) Color.White else Color(0xFF66666A), 21.dp)
                    }
                    RailTapSlot(
                        enabled = redoStack.isNotEmpty(),
                        onClick = {
                            if (redoStack.isNotEmpty()) {
                                undoStack.add(draft)
                                draft = redoStack.removeAt(redoStack.lastIndex)
                                AppearanceEditorController.liveDraft = draft
                            }
                        },
                    ) {
                        EditorRedoIcon(if (redoStack.isNotEmpty()) Color.White else Color(0xFF66666A), 21.dp)
                    }

                    Box(Modifier.width(20.dp).height(1.dp).background(EditorRailDivider))

                    // Hold-to-compare button: holding temporarily shows state BEFORE edits
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (comparingOriginal) Color.White else Color.Transparent)
                            .pointerInput(savedAppearance, draft, isDirty) {
                                detectTapGestures(
                                    onPress = {
                                        if (!isDirty) return@detectTapGestures
                                        comparingOriginal = true
                                        AppearanceEditorController.liveDraft = savedAppearance
                                        try {
                                            tryAwaitRelease()
                                        } finally {
                                            comparingOriginal = false
                                            AppearanceEditorController.liveDraft = draft
                                        }
                                    },
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        EditorContrastIcon(
                            tint = when {
                                comparingOriginal -> Color.Black
                                isDirty -> Color.White
                                else -> Color(0xFF66666A)
                            },
                            size = 21.dp,
                        )
                    }

                    Box(Modifier.width(20.dp).height(1.dp).background(EditorRailDivider))

                    RailTapSlot(
                        enabled = draft != GeneAppearance(),
                        onClick = { showResetDialog = true },
                    ) {
                        EditorResetIcon(if (draft != GeneAppearance()) Color.White else Color(0xFF66666A), 21.dp)
                    }
                }
            }

            // RIGHT VERTICAL CAPSULE PILL (8 live screen switchers with white active circle)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = topChromeH, bottom = bottomChromeH, end = 10.dp)
                    .fillMaxHeight(),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Column(
                    modifier = Modifier
                        .width(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(EditorPillBg)
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    PreviewScreen.entries.forEach { scr ->
                        val active = activeScreen == scr
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (active) Color.White else Color.Transparent)
                                .clickable { switchLiveScreen(scr) },
                            contentAlignment = Alignment.Center,
                        ) {
                            PreviewScreenVectorIcon(
                                screen = scr,
                                tint = if (active) Color.Black else Color(0xFFF2F2F7),
                                size = 21.dp,
                            )
                        }
                    }
                }
            }

            // BOTTOM AREA: Dynamic Settings Content Slot + Hairline + Category Strip
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = bottomInset),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(animPanelHeight),
                ) {
                    when (activeCategory) {
                        AppearanceCategory.QUICK -> {
                            AppearanceQuickTab(
                                draft = draft,
                                isDarkNow = isDarkNow,
                                activeTool = quickTool,
                                onSelectTool = { tool ->
                                    quickTool = tool
                                    if (tool == null) {
                                        quickScreenSampleTarget = null
                                        inspectorActive = false
                                    }
                                },
                                onPickColor = { token, argb ->
                                    val base = AppearanceEditorController.liveDraft ?: draft
                                    updateDraft(applyColorWithInheritance(base, token, argb, isDarkNow), coalesceKey = "quick_${token.id}")
                                },
                                onPickFont = { fontId ->
                                    val base = AppearanceEditorController.liveDraft ?: draft
                                    updateDraft(applyQuickFont(base, fontId), coalesceKey = "quick_font")
                                },
                                onStartScreenSample = { token ->
                                    quickScreenSampleTarget = token
                                    inspectorActive = true
                                },
                            )
                        }
                        AppearanceCategory.COLOR -> {
                            AppearanceColorTab(
                                draft = draft,
                                isDarkNow = isDarkNow,
                                activeSubCategory = activeColorSub,
                                editingToken = editingColorToken,
                                highlightedToken = highlightedToken,
                                inspectorActive = inspectorActive,
                                onSelectSubCategory = { sub ->
                                    activeColorSub = sub
                                    editingColorToken = null
                                },
                                onToggleInspector = {
                                    quickScreenSampleTarget = null
                                    inspectorActive = !inspectorActive
                                    if (inspectorActive) editingColorToken = null
                                },
                                onOpenTokenPicker = { token ->
                                    inspectorActive = false
                                    highlightedToken = token
                                    editingColorToken = token
                                },
                                onCloseTokenPicker = {
                                    editingColorToken = null
                                },
                                onPickColor = { token, argb ->
                                    val base = AppearanceEditorController.liveDraft ?: draft
                                    updateDraft(applyColorWithInheritance(base, token, argb, isDarkNow), coalesceKey = "color_${token.id}")
                                },
                                onUnlockToken = { token ->
                                    val base = AppearanceEditorController.liveDraft ?: draft
                                    updateDraft(unlockColorToken(base, token, isDarkNow))
                                },
                            )
                        }
                        AppearanceCategory.FONT -> {
                            AppearanceFontTab(
                                draft = draft,
                                activeRole = activeFontRole,
                                activeParam = activeFontParam,
                                onSelectRole = { activeFontRole = it },
                                onSelectParam = { activeFontParam = it },
                                onUpdateAppearance = { next, coalesceKey ->
                                    updateDraft(next, coalesceKey = coalesceKey)
                                },
                                onResetFonts = {
                                    val base = AppearanceEditorController.liveDraft ?: draft
                                    updateDraft(resetAllFontTokens(base))
                                },
                            )
                        }
                        AppearanceCategory.SIZES -> {
                            AppearanceSizesTab(
                                draft = draft,
                                activeCategory = activeSizeCategory,
                                onSelectCategory = { activeSizeCategory = it },
                                onUpdateAppearance = { next, coalesceKey ->
                                    updateDraft(next, coalesceKey = coalesceKey)
                                },
                                onResetSizes = {
                                    val base = AppearanceEditorController.liveDraft ?: draft
                                    updateDraft(resetAllSizeTokens(base))
                                },
                            )
                        }
                        AppearanceCategory.HOME -> {
                            AppearanceHomeTab(
                                draft = draft,
                                activeSubTab = activeHomeSubTab,
                                onSelectSubTab = { activeHomeSubTab = it },
                                onUpdateAppearance = { next, coalesceKey ->
                                    updateDraft(next, coalesceKey = coalesceKey)
                                },
                                onRequestReset = { showHomeResetDialog = true },
                            )
                        }
                        AppearanceCategory.LIBRARY -> {
                            AppearanceLibraryTab(
                                draft = draft,
                                activeSubTab = activeLibrarySubTab,
                                onSelectSubTab = { activeLibrarySubTab = it },
                                onUpdateAppearance = { next, coalesceKey ->
                                    updateDraft(next, coalesceKey = coalesceKey)
                                },
                                onRequestReset = { showLibraryResetDialog = true },
                            )
                        }
                        else -> Unit
                    }
                }

                if (!hideCategoryStrip) {
                    // Subtle hairline divider above category bar (exact match to f_000 / f_122)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.8.dp)
                            .background(EditorDivider),
                    )

                    // Bottom category strip: fixed "Все" pill + scrollable 30 categories
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 10.dp, start = 12.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // Fixed "Все" pill
                        Row(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(50))
                                .background(EditorPillBg)
                                .clickable { showAllSettings = true }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            EditorAllGridIcon(Color.White, size = 17.dp)
                            Text(
                                text = "Все",
                                color = Color.White,
                                fontSize = 13.5.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }

                        // Scrollable categories: white pill when active, transparent clean icon+text when inactive
                        LazyRow(
                            state = categoryListState,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            contentPadding = PaddingValues(end = 14.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            items(AppearanceCategory.entries, key = { it.id }) { cat ->
                                val sel = cat == activeCategory
                                val mod = cat in modifiedSet
                                Row(
                                    modifier = Modifier
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (sel) Color.White else Color.Transparent)
                                        .clickable { selectCategory(cat) }
                                        .padding(horizontal = if (sel) 15.dp else 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                ) {
                                    CategoryVectorIcon(
                                        category = cat,
                                        tint = if (sel) Color.Black else Color(0xFFE5E5EA),
                                        size = 18.dp,
                                    )
                                    Text(
                                        text = cat.label,
                                        color = if (sel) Color.Black else Color(0xFFE5E5EA),
                                        fontSize = 13.5.sp,
                                        lineHeight = 16.sp,
                                        fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Medium,
                                        maxLines = 1,
                                    )
                                    if (mod) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(EditorOrange),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // "ВСЕ НАСТРОЙКИ" FULL SHEET (1-to-1 pixel copy of part1 screenshots 2–5!)
            AnimatedVisibility(
                visible = showAllSettings,
                enter = fadeIn() + slideInVertically { it / 5 },
                exit = fadeOut() + slideOutVertically { it / 5 },
                modifier = Modifier.fillMaxSize(),
            ) {
                AllSettingsSheet(
                    modifiedSet = modifiedSet,
                    topOffset = topInset + 72.dp,
                    bottomInset = bottomInset,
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

            // Reset confirmation dialogs
            if (showHomeResetDialog) {
                EditorConfirmModal(
                    title = "Сбросить настройки «Главной»?",
                    message = "Порядок и видимость секций, а также размер верхнего блока «Герой» вернутся к стандартным. Действие можно отменить кнопкой Undo слева.",
                    primaryText = "Сбросить",
                    secondaryText = "Не надо",
                    onPrimary = {
                        val base = AppearanceEditorController.liveDraft ?: draft
                        updateDraft(resetHomeAppearance(base))
                        showHomeResetDialog = false
                    },
                    onSecondary = { showHomeResetDialog = false },
                )
            }
            if (showLibraryResetDialog) {
                EditorConfirmModal(
                    title = "Сбросить настройки «Медиатеки»?",
                    message = "Порядок вкладок, стартовая вкладка, вид, сортировка и параметры шапок вернутся к стандартным. Действие можно отменить кнопкой Undo слева.",
                    primaryText = "Сбросить",
                    secondaryText = "Не надо",
                    onPrimary = {
                        val base = AppearanceEditorController.liveDraft ?: draft
                        updateDraft(resetLibraryAppearance(base))
                        showLibraryResetDialog = false
                    },
                    onSecondary = { showLibraryResetDialog = false },
                )
            }
            if (showResetDialog) {
                EditorConfirmModal(
                    title = "Сбросить всё оформление?",
                    message = "Цвета, шрифты, фоны и раскладка станут как в Gene. Сохранённые темы останутся, а стрелка «Отменить» слева вернёт всё назад.",
                    primaryText = "Сбросить",
                    secondaryText = "Не надо",
                    onPrimary = {
                        updateDraft(GeneAppearance())
                        showResetDialog = false
                    },
                    onSecondary = { showResetDialog = false },
                )
            }

            // Unsaved exit confirmation
            if (showExitSheet) {
                EditorConfirmModal(
                    title = "Сохранить оформление?",
                    message = "Без «Готово» правки этого раза не сохранятся.",
                    primaryText = "Сохранить",
                    secondaryText = "Выйти без изменений",
                    onPrimary = {
                        scope.launch {
                            AppearanceStore.save(context, draft)
                            showExitSheet = false
                            AppearanceEditorController.close()
                        }
                    },
                    onSecondary = {
                        showExitSheet = false
                        AppearanceEditorController.close()
                    },
                )
            }

            // Eyedropper inspector mode overlay over preview viewport
            if (inspectorActive) {
                val latestSampleTarget by rememberUpdatedState(quickScreenSampleTarget)
                val latestDark by rememberUpdatedState(isDarkNow)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = bottomChromeH)
                        .pointerInput(activeScreen, viewportBoundsInRoot, hostTopLeftInRoot) {
                            detectTapGestures { localTap ->
                                val rootTap = hostTopLeftInRoot + localTap
                                val matched = if (viewportBoundsInRoot.contains(rootTap)) {
                                    val direct = ColorInspectorRegistry.hitTest(rootTap)
                                    val nx = ((rootTap.x - viewportBoundsInRoot.left) / viewportBoundsInRoot.width.coerceAtLeast(1f)).coerceIn(0f, 1f)
                                    val ny = ((rootTap.y - viewportBoundsInRoot.top) / viewportBoundsInRoot.height.coerceAtLeast(1f)).coerceIn(0f, 1f)
                                    direct ?: fallbackInspectToken(activeScreen, nx, ny)
                                } else null
                                val target = latestSampleTarget
                                inspectorActive = false
                                quickScreenSampleTarget = null
                                if (matched != null) {
                                    if (target != null) {
                                        val base = AppearanceEditorController.liveDraft ?: draft
                                        val sampledArgb = matched.resolvedArgb(base, latestDark)
                                        updateDraft(applyColorWithInheritance(base, target, sampledArgb, latestDark))
                                        inspectorBanner = "${target.label}: взят цвет «${matched.label}»"
                                    } else {
                                        activeColorSub = matched.subCategory
                                        highlightedToken = matched
                                        editingColorToken = null
                                        inspectorBanner = "${matched.subCategory.label} · ${matched.label}"
                                    }
                                }
                            }
                        },
                ) {
                    // Subtle border highlight around the scaled live viewport
                    val viewW = fullW * animScale
                    val viewH = fullH * animScale
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = (targetCenterY - viewH / 2f).coerceAtLeast(0.dp))
                            .width(viewW)
                            .height(viewH)
                            .border(2.dp, EditorOrange, RoundedCornerShape(30.dp)),
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = topChromeH + 8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xE6151517))
                            .border(1.dp, EditorOrange.copy(alpha = 0.7f), RoundedCornerShape(50))
                            .padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                    ) {
                        EditorEyedropperIcon(EditorOrange, size = 15.dp)
                        Text(
                            text = "Нажмите на элемент",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable {
                                    inspectorActive = false
                                    quickScreenSampleTarget = null
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text("Отмена", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Tooltip after eyedropper picks a token
            inspectorBanner?.let { banner ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = topChromeH + 10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xE618181B))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text(banner, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Hold-to-compare indicator pill over viewport
            if (comparingOriginal) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = topChromeH + 10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xD9000000))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text("До изменений", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun RailTapSlot(
    enabled: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun AllSettingsSheet(
    modifiedSet: Set<AppearanceCategory>,
    topOffset: androidx.compose.ui.unit.Dp,
    bottomInset: androidx.compose.ui.unit.Dp,
    onSelectCategory: (AppearanceCategory) -> Unit,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()

    val grouped = remember(q) {
        AppearanceGroup.entries.mapNotNull { grp ->
            val items = AppearanceCategory.entries.filter { cat ->
                cat.group == grp && (q.isEmpty() || cat.label.lowercase().contains(q) || cat.subtitle.lowercase().contains(q))
            }
            if (items.isEmpty()) null else grp to items
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA6000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onDismiss() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topOffset)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(SheetBg)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {}
                .padding(horizontal = 20.dp),
        ) {
            // Drag handle pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF454549)),
                )
            }

            // Title row: Все настройки + ×
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Все настройки",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onDismiss() },
                    contentAlignment = Alignment.Center,
                ) {
                    EditorCloseIcon(Color.White, size = 21.dp)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Rounded search pill: 🔍 Найти: кнопки, обложки, шрифт ...
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(50))
                    .background(SheetSearchBg)
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PreviewScreenVectorIcon(PreviewScreen.SEARCH, tint = Color.White, size = 22.dp)
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Найти: кнопки, обложки, шрифт ...",
                            color = EditorMuted,
                            fontSize = 15.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 15.5.sp),
                        cursorBrush = SolidColor(Color.White),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    Box(
                        modifier = Modifier.size(24.dp).clickable { query = "" },
                        contentAlignment = Alignment.Center,
                    ) {
                        EditorCloseIcon(EditorMuted, size = 15.dp)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Status line: "Пока всё как в Gene" or modified count + reset
            if (modifiedSet.isEmpty()) {
                Text(
                    text = "Пока всё как в Gene",
                    color = EditorMuted,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Medium,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(EditorOrange))
                        Text(
                            text = "Изменено: ${modifiedSet.size}",
                            color = EditorMuted,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Text(
                        text = "Сбросить всё",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onResetAll() },
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Grouped flat list matching part1 screenshots 2–5
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = bottomInset + 24.dp),
            ) {
                grouped.forEach { (group, categories) ->
                    item(key = "grp_${group.name}") {
                        Text(
                            text = group.title,
                            color = EditorMuted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 16.dp, bottom = 10.dp),
                        )
                    }
                    items(categories, key = { it.id }) { cat ->
                        val mod = cat in modifiedSet
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCategory(cat) }
                                .padding(vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            CategoryVectorIcon(category = cat, tint = Color.White, size = 24.dp)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = cat.label,
                                        color = Color(0xFFF5F5F7),
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Normal,
                                    )
                                    if (mod) {
                                        Box(Modifier.size(6.dp).clip(CircleShape).background(EditorOrange))
                                    }
                                }
                                Text(
                                    text = cat.subtitle,
                                    color = EditorMuted,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            EditorChevronRightIcon(tint = Color(0xFFC7C7CC), size = 18.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveShowcaseViewportOverlay(
    dark: Boolean,
    appearance: GeneAppearance,
) {
    val bg = ColorToken.PAGE.resolvedColor(appearance, dark)
    val surface = ColorToken.TILE.resolvedColor(appearance, dark)
    val recess = ColorToken.RECESS.resolvedColor(appearance, dark)
    val text = ColorToken.TEXT_PRIMARY.resolvedColor(appearance, dark)
    val sub = ColorToken.TEXT_SECONDARY.resolvedColor(appearance, dark)
    val tertiary = ColorToken.TEXT_TERTIARY.resolvedColor(appearance, dark)
    val lines = ColorToken.TEXT_LINES.resolvedColor(appearance, dark)
    val accent = ColorToken.ACCENT.resolvedColor(appearance, dark)
    val accentSoft = ColorToken.ACCENT_SOFT.resolvedColor(appearance, dark)
    val btnBg = ColorToken.BUTTON_BG.resolvedColor(appearance, dark)
    val onBtn = ColorToken.ON_BUTTON.resolvedColor(appearance, dark)
    val btnSec = ColorToken.BUTTON_SECONDARY.resolvedColor(appearance, dark)
    val btnOutline = ColorToken.BUTTON_OUTLINE.resolvedColor(appearance, dark)
    val glass = ColorToken.GLASS_FILL.resolvedColor(appearance, dark)
    val glassStroke = ColorToken.GLASS_STROKE.resolvedColor(appearance, dark)
    val skeleton = ColorToken.LOAD_PLACEHOLDER.resolvedColor(appearance, dark)
    val shimmer = ColorToken.LOAD_SHIMMER.resolvedColor(appearance, dark)
    val coverRaster = ColorToken.COVER_RASTER.resolvedColor(appearance, dark)
    val coverText = ColorToken.COVER_TEXT.resolvedColor(appearance, dark)
    val coverCaption = ColorToken.COVER_CAPTION.resolvedColor(appearance, dark)
    val cardShape = edgeShapeFor(appearance)
    val headFamily = remember(appearance.headingFont, appearance.customFontPath) {
        AppearanceFonts.resolve(appearance.headingFont, appearance.customFontPath)
    }
    val bodyFamily = remember(appearance.bodyFont, appearance.customFontPath) {
        AppearanceFonts.resolve(appearance.bodyFont, appearance.customFontPath)
    }
    val numFamily = remember(appearance.numbersFont, appearance.customFontPath) {
        AppearanceFonts.resolve(appearance.numbersFont, appearance.customFontPath)
    }

    val showcasePadY = (44f * appearance.density).dp
    val showcasePadX = (20f * appearance.density).dp
    val showcaseGap = (12f * appearance.density).dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .colorInspectTarget(ColorToken.PAGE)
            .padding(horizontal = showcasePadX, vertical = showcasePadY),
        verticalArrangement = Arrangement.spacedBy(showcaseGap),
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                AppearanceFonts.applyCase("Витрина", appearance.headingCase),
                fontFamily = headFamily,
                fontWeight = AppearanceFonts.adjustedWeight(FontWeight.Bold, appearance.headingWeightDelta),
                letterSpacing = appearance.headingTracking.em,
                color = text,
                fontSize = 24.sp,
                modifier = Modifier.colorInspectTarget(ColorToken.TEXT_PRIMARY),
            )
            Text(
                AppearanceFonts.applyCase("03:42", appearance.numbersCase),
                fontFamily = numFamily,
                fontWeight = AppearanceFonts.adjustedWeight(FontWeight.SemiBold, appearance.numbersWeightDelta),
                letterSpacing = appearance.numbersTracking.em,
                color = sub,
                fontSize = 14.sp,
            )
        }
        Text(
            AppearanceFonts.applyCase("Все цвета и шрифты на одном экране", appearance.bodyCase),
            fontFamily = bodyFamily,
            fontWeight = AppearanceFonts.adjustedWeight(FontWeight.Normal, appearance.bodyWeightDelta),
            letterSpacing = appearance.bodyTracking.em,
            color = sub,
            fontSize = 13.5.sp,
            modifier = Modifier.colorInspectTarget(ColorToken.TEXT_SECONDARY),
        )

        // Surface + Recess + Divider
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(surface)
                .colorInspectTarget(ColorToken.TILE)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Плитка и углубление", color = text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.colorInspectTarget(ColorToken.TEXT_PRIMARY))
            Text("Третий текст и разделитель", color = tertiary, fontSize = 12.5.sp, modifier = Modifier.colorInspectTarget(ColorToken.TEXT_TERTIARY))
            Box(Modifier.fillMaxWidth().height(1.dp).background(lines).colorInspectTarget(ColorToken.TEXT_LINES))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(recess)
                    .colorInspectTarget(ColorToken.RECESS)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text("Углубление", color = sub, fontSize = 12.5.sp)
            }
        }

        // Accent + Buttons
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(cardShape)
                    .background(btnBg)
                    .border(1.dp, btnOutline, cardShape)
                    .colorInspectTarget(ColorToken.BUTTON_BG),
                contentAlignment = Alignment.Center,
            ) {
                Text("Кнопка", color = onBtn, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.colorInspectTarget(ColorToken.ON_BUTTON))
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(cardShape)
                    .background(btnSec)
                    .colorInspectTarget(ColorToken.BUTTON_SECONDARY),
                contentAlignment = Alignment.Center,
            ) {
                Text("Вторая", color = text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(cardShape)
                    .background(accentSoft)
                    .border(1.dp, accent, cardShape)
                    .colorInspectTarget(ColorToken.ACCENT),
                contentAlignment = Alignment.Center,
            ) {
                Text("Акцент", color = accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // Glass pill + Loading skeleton
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(glass)
                    .border(1.dp, glassStroke, RoundedCornerShape(18.dp))
                    .colorInspectTarget(ColorToken.GLASS_FILL)
                    .padding(14.dp),
            ) {
                Text("Стекло", color = text, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(skeleton)
                    .colorInspectTarget(ColorToken.LOAD_PLACEHOLDER)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.size(16.dp).clip(CircleShape).background(shimmer).colorInspectTarget(ColorToken.LOAD_SHIMMER))
                Text("Загрузка", color = tertiary, fontSize = 13.sp)
            }
        }

        // Over-covers mini preview card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((64f * appearance.rowHeightScale).dp)
                .clip(RoundedCornerShape(16.dp))
                .background(coverRaster)
                .colorInspectTarget(ColorToken.COVER_RASTER)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxHeight()) {
                Text("Текст на обложке", color = coverText, fontSize = 14.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.colorInspectTarget(ColorToken.COVER_TEXT))
                Text("Подпись на обложке", color = coverCaption, fontSize = 12.sp, lineHeight = 15.sp, modifier = Modifier.colorInspectTarget(ColorToken.COVER_CAPTION))
            }
        }

        // Vector icons stroke-width showcase (live bound to iconStrokeWidthDp)
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(surface)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            val iconStrokeDp = appearance.iconStrokeWidthDp.coerceIn(1.5f, 3.0f)
            // Heart, Play triangle, Note, Search
            Canvas(Modifier.size(22.dp)) {
                val st = Stroke(width = iconStrokeDp.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val w = size.width; val h = size.height
                drawCircle(color = text, radius = w * 0.36f, center = Offset(w * 0.44f, h * 0.44f), style = st)
                drawLine(color = text, start = Offset(w * 0.70f, h * 0.70f), end = Offset(w * 0.90f, h * 0.90f), strokeWidth = st.width, cap = StrokeCap.Round)
            }
            Canvas(Modifier.size(22.dp)) {
                val st = Stroke(width = iconStrokeDp.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val w = size.width; val h = size.height
                val p = Path().apply {
                    moveTo(w * 0.28f, h * 0.18f)
                    lineTo(w * 0.80f, h * 0.50f)
                    lineTo(w * 0.28f, h * 0.82f)
                    close()
                }
                drawPath(p, color = accent, style = st)
            }
            Canvas(Modifier.size(22.dp)) {
                val st = Stroke(width = iconStrokeDp.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val w = size.width; val h = size.height
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.82f)
                    cubicTo(w * 0.14f, h * 0.58f, w * 0.14f, h * 0.22f, w * 0.35f, h * 0.22f)
                    cubicTo(w * 0.44f, h * 0.22f, w * 0.50f, h * 0.32f, w * 0.50f, h * 0.32f)
                    cubicTo(w * 0.50f, h * 0.32f, w * 0.56f, h * 0.22f, w * 0.65f, h * 0.22f)
                    cubicTo(w * 0.86f, h * 0.22f, w * 0.86f, h * 0.58f, w * 0.50f, h * 0.82f)
                    close()
                }
                drawPath(p, color = text, style = st)
            }
        }
    }
}

@Composable
private fun EditorConfirmModal(
    title: String,
    message: String,
    primaryText: String,
    secondaryText: String,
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
                .fillMaxWidth(0.84f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1A1A1E))
                .clickable(enabled = false) {}
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(message, color = EditorMuted, fontSize = 14.sp, lineHeight = 19.sp)
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
                    .clickable { onPrimary() },
                contentAlignment = Alignment.Center,
            ) {
                Text(primaryText, color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(EditorPillBg)
                    .clickable { onSecondary() },
                contentAlignment = Alignment.Center,
            ) {
                Text(secondaryText, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

/** Fallback route shim in case anything navigates to [AppearanceEditorRoute]. */
@Composable
fun AppearanceEditorScreen(onClose: () -> Unit) {
    LaunchedEffect(Unit) {
        AppearanceEditorController.open()
        onClose()
    }
}
