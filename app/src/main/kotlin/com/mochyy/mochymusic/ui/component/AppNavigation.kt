// AppNavigation.kt

package com.mochyy.mochymusic.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.mochyy.mochymusic.ui.appearance.ColorToken
import com.mochyy.mochymusic.ui.appearance.colorInspectTarget
import com.mochyy.mochymusic.ui.screens.Screens
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.size
import com.mochyy.mochymusic.LocalGlassState

@Immutable
private data class NavItemState(
    val isSelected: Boolean,
    val iconRes: Int
)

/**
 * Navigates to a top-level tab exactly the way the navigation bar does.
 *
 * Anything that jumps to a tab from inside another tab MUST use this rather than a plain
 * `navigate(route)`, and the reason is subtle enough to be worth spelling out.
 *
 * A plain `navigate("settings")` from the profile menu pushes Settings on top of the *Home* tab's
 * stack, because that is where you were standing. Tapping Home in the bar then runs
 * `popUpTo(startDestination) { saveState = true }`, which sweeps that pushed Settings entry into
 * the state saved *for Home* — and `restoreState = true` on the very same call immediately puts it
 * back. The result is that tapping Home lands you on Settings, which is precisely the bug this
 * fixes, and it looks like the bar is ignoring you when in fact it is faithfully restoring a stack
 * that Settings should never have been part of.
 *
 * Going through here instead means a tab is always entered *as* a tab, so it never becomes a child
 * of whichever tab happened to be on screen when you left.
 */
fun NavController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * a tap on a tab. another tab: switch to it, back on the page you left it on. the tab you're in:
 * from one of its pages, back to the tab's own page (as every tab bar does); already there, the
 * page scrolls to its top.
 */
fun NavController.onTabTapped(screen: Screens, isSelectedTab: Boolean, scrollToTop: () -> Unit) {
    if (!isSelectedTab) {
        navigateToTab(screen.route)
        return
    }
    if (currentDestination?.route == screen.route) {
        currentBackStackEntry?.savedStateHandle?.set("scrollToTop", true)
        scrollToTop()
        return
    }
    if (!popBackStack(screen.route, inclusive = false)) navigateToTab(screen.route)
}

@Stable
private fun isRouteSelected(currentRoute: String?, screenRoute: String, navigationItems: List<Screens>): Boolean {
    if (currentRoute == null) return false
    if (currentRoute == screenRoute) return true
    return navigationItems.any { it.route == screenRoute } &&
           currentRoute.startsWith("$screenRoute/")
}

private val RouteOwners: List<Pair<String, String>> = listOf(
    "search/" to "search_input",
    "genre/" to "search_input",
    "youtube_browse/" to "search_input",
    "browse/" to "search_input",
    "library/" to "library",
    "cipher_settings" to "settings",
    "playback_diagnostics" to "settings",
    "mochy_settings" to "settings",
    "general_settings" to "settings",
    "playback_settings" to "settings",
    "now_playing_settings" to "settings",
    "experimental_settings" to "settings",
    "developer_space" to "settings",
    "developer_playground" to "settings",
    "storage_settings" to "settings",
    "import_sync" to "settings",
    "import_providers" to "settings",
    "import_tunemymusic" to "settings",
    "import_progress" to "settings",
    "youtube_sync" to "settings",
    "youtube_login" to "settings",
    "account_import/" to "settings",
    "equalizer" to "settings",
)

private fun owningTabRoute(currentRoute: String?, navigationItems: List<Screens>): String? {
    if (currentRoute == null) return null
    navigationItems.firstOrNull { isRouteSelected(currentRoute, it.route, navigationItems) }
        ?.let { return it.route }
    RouteOwners.firstOrNull { (prefix, _) ->
        currentRoute == prefix || currentRoute.startsWith(prefix)
    }?.let { return it.second }

    // Catch-all so RouteOwners does not have to stay exhaustive: every settings sub-screen is
    // owned by the settings tab without anyone having to list it. Only a fallback now; the back
    // stack decides the tab whenever it has a tab page in it (see owningTab).
    if (currentRoute.endsWith("_settings") || currentRoute.startsWith("settings")) return "settings"
    return null
}

/**
 * the tab the page on screen belongs to: the nearest tab page under it in the back stack.
 *
 * the bar used to remember the last tab it could name from the current route alone, and keep it
 * for routes no tab claims (albums, playlists, artists). that went wrong two ways: switching back
 * to a tab restores the page you left it on, so coming back to the Library's album kept Home lit;
 * and the remembered value was dropped whenever the bar left the screen (the player's full view,
 * the recap), so it came back as Home. the back stack always knows: a tab is entered with
 * [navigateToTab], so every page sits above the tab page it was opened from.
 */
fun owningTab(backStack: List<NavBackStackEntry>, navigationItems: List<Screens>): String {
    val tabRoutes = navigationItems.mapTo(HashSet()) { it.route }
    backStack.asReversed().firstOrNull { it.destination.route in tabRoutes }
        ?.destination?.route
        ?.let { return it }
    // a stack without a tab page under it (a deep link): go by the route, else the first tab
    return owningTabRoute(backStack.lastOrNull()?.destination?.route, navigationItems)
        ?: navigationItems.firstOrNull()?.route.orEmpty()
}

/**
 * which tab each page belongs to, kept by entry so a page that has already left the stack (the
 * one a tab switch saved away) can still be placed. the tab slide reads this: an album open in
 * the Library slides like the Library, not like a page no tab owns.
 */
class TabOwnership(private val navigationItems: List<Screens>) {
    private val tabRoutes = navigationItems.map { it.route }
    private val owners = HashMap<String, String>()

    fun update(backStack: List<NavBackStackEntry>) {
        var owner: String? = null
        backStack.forEach { entry ->
            val route = entry.destination.route
            if (route != null && route in tabRoutes) owner = route
            owner?.let { owners[entry.id] = it }
        }
        // saved tab stacks keep their entries' ids, so only trim when it has clearly grown stale
        if (owners.size > 400) {
            val live = backStack.mapTo(HashSet()) { it.id }
            owners.keys.retainAll(live)
        }
    }

    /** the tab's position in the bar, or -1 when nothing places it */
    fun indexOf(entry: NavBackStackEntry, backStack: List<NavBackStackEntry>): Int {
        update(backStack)
        val owner = owners[entry.id] ?: entry.destination.route?.takeIf { it in tabRoutes }
            ?: owningTabRoute(entry.destination.route, navigationItems)
        return tabRoutes.indexOf(owner)
    }
}

/** The bar itself, a stadium the mini player's 64dp matches. */
internal val NavBarHeight = 64.dp
internal val NavBarShape = RoundedCornerShape(50)

/** How bright an unlit tab's icon is. */
private const val UnlitIconAlpha = 0.7f

@Composable
fun AppNavigationBar(
    navigationItems: List<Screens>,
    currentRoute: String?,
    /** from [owningTab]: the tab the page on screen belongs to */
    selectedTabRoute: String,
    onItemClick: (Screens, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    pureBlack: Boolean = false,
    slimNav: Boolean = false,
    /** a second quick tap on Search: straight into typing */
    onSearchDoubleTap: (() -> Unit)? = null,
    /** "module/page" while one of a module's pages is on screen, so a look's bar can light its tab */
    currentPage: String? = null,
    /** opens a look's own tab page */
    onOpenRoute: (String) -> Unit = {},
    /** the player is over the app, so a look's moving bar can rest */
    obscured: () -> Boolean = { false },
) {
    // a look with a nav bar of its own draws it in this one's place
    val moduleBar = com.mochyy.mochymusic.modules.skin.ActiveSkin.bar
    if (moduleBar != null) {
        ModuleNavBar(
            active = moduleBar,
            navigationItems = navigationItems,
            selectedTabRoute = selectedTabRoute,
            currentPage = currentPage,
            onItemClick = onItemClick,
            onOpenRoute = onOpenRoute,
            onSearchDoubleTap = onSearchDoubleTap,
            pureBlack = pureBlack,
            obscured = obscured,
            modifier = modifier,
        )
        return
    }
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
                .padding(vertical = 8.dp)
                .align(Alignment.TopCenter)
                .height(NavBarHeight),
            contentAlignment = Alignment.Center,
        ) {
            // the bar is a small flat card: no glass, no shadow, the lit tab sits on a square of its own
            Row(
                modifier = Modifier
                    .height(NavBarHeight)
                    .clip(MinimalNavShape)
                    .background(MinimalNavSurface)
                    .colorInspectTarget(ColorToken.GLASS_FILL)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                navigationItems.forEach { screen ->
                    // lit = the tab this page belongs to. what a tap on it does (scroll to the top
                    // on the tab's own page, back to that page from deeper in) is the caller's call
                    MinimalNavTab(
                        screen = screen,
                        isSelected = screen.route == selectedTabRoute,
                        onItemClick = onItemClick,
                        onDoubleTap = onSearchDoubleTap.takeIf { screen == Screens.Search },
                    )
                }
            }
        }
    }
}

private val MinimalNavShape = RoundedCornerShape(24.dp)
private val MinimalNavTileShape = RoundedCornerShape(17.dp)
private val MinimalNavSurface get() = com.mochyy.mochymusic.ui.theme.AppPalette.navSurface
private val MinimalNavTileLit get() = com.mochyy.mochymusic.ui.theme.AppPalette.tile
private val MinimalNavAccent get() = com.mochyy.mochymusic.ui.theme.AppPalette.customAccent ?: if (com.mochyy.mochymusic.ui.theme.AppPalette.dark) Color(0xFFA8C7FA) else Color(0xFF1A5FD0)
private val MinimalNavIdle get() = com.mochyy.mochymusic.ui.theme.AppPalette.customTertiaryInk ?: Color(0xFF8E8E93)

/**
 * Vector stroke-based tab icons for the bottom pill bar, dynamically reacting to [strokeWidthDp]
 * from the «Размеры» -> «Иконки» slider (1.50..3.00 dp).
 */
@Composable
private fun NavBarStrokeIcon(
    screen: Screens,
    tint: Color,
    isSelected: Boolean,
    strokeWidthDp: Float,
    size: Dp = 25.dp,
) {
    val clampedStroke = strokeWidthDp.coerceIn(1.50f, 3.00f)
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        fun sx(v: Float) = v / 24f * w
        fun sy(v: Float) = v / 24f * h
        fun pt(x: Float, y: Float) = Offset(sx(x), sy(y))
        val swPx = clampedStroke.dp.toPx()
        val st = Stroke(width = swPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val fillTint = if (isSelected) tint.copy(alpha = 0.16f) else Color.Transparent

        when (screen) {
            Screens.Home -> {
                val house = Path().apply {
                    moveTo(sx(12f), sy(3.4f))
                    lineTo(sx(19.9f), sy(9.8f))
                    quadraticTo(sx(20.6f), sy(10.4f), sx(20.6f), sy(11.4f))
                    lineTo(sx(20.6f), sy(18.2f))
                    quadraticTo(sx(20.6f), sy(20.6f), sx(18.2f), sy(20.6f))
                    lineTo(sx(5.8f), sy(20.6f))
                    quadraticTo(sx(3.4f), sy(20.6f), sx(3.4f), sy(18.2f))
                    lineTo(sx(3.4f), sy(11.4f))
                    quadraticTo(sx(3.4f), sy(10.4f), sx(4.1f), sy(9.8f))
                    close()
                }
                if (isSelected) drawPath(house, color = fillTint)
                drawPath(house, color = tint, style = st)
                drawLine(
                    color = tint,
                    start = pt(12f, 14.3f),
                    end = pt(12f, 18.2f),
                    strokeWidth = swPx,
                    cap = StrokeCap.Round,
                )
            }

            Screens.Search -> {
                val radius = w * (6.5f / 24f)
                val center = pt(10.6f, 10.6f)
                if (isSelected) drawCircle(color = fillTint, radius = radius, center = center)
                drawCircle(color = tint, radius = radius, center = center, style = st)
                drawLine(
                    color = tint,
                    start = pt(15.4f, 15.4f),
                    end = pt(20.2f, 20.2f),
                    strokeWidth = swPx,
                    cap = StrokeCap.Round,
                )
            }

            Screens.Library -> {
                val folder = Path().apply {
                    moveTo(sx(3.4f), sy(7.6f))
                    quadraticTo(sx(3.4f), sy(5.2f), sx(5.8f), sy(5.2f))
                    lineTo(sx(9.1f), sy(5.2f))
                    quadraticTo(sx(10.2f), sy(5.2f), sx(10.9f), sy(6.0f))
                    lineTo(sx(12.0f), sy(7.3f))
                    lineTo(sx(18.2f), sy(7.3f))
                    quadraticTo(sx(20.6f), sy(7.3f), sx(20.6f), sy(9.7f))
                    lineTo(sx(20.6f), sy(17.2f))
                    quadraticTo(sx(20.6f), sy(19.6f), sx(18.2f), sy(19.6f))
                    lineTo(sx(5.8f), sy(19.6f))
                    quadraticTo(sx(3.4f), sy(19.6f), sx(3.4f), sy(17.2f))
                    close()
                }
                if (isSelected) drawPath(folder, color = fillTint)
                drawPath(folder, color = tint, style = st)
            }

            Screens.Settings -> {
                val outer = Path().apply {
                    moveTo(sx(12f), sy(3.6f))
                    lineTo(sx(19.3f), sy(7.8f))
                    lineTo(sx(19.3f), sy(16.2f))
                    lineTo(sx(12f), sy(20.4f))
                    lineTo(sx(4.7f), sy(16.2f))
                    lineTo(sx(4.7f), sy(7.8f))
                    close()
                }
                if (isSelected) {
                    val holeR = w * (3.0f / 24f)
                    val filled = Path().apply {
                        fillType = PathFillType.EvenOdd
                        addPath(outer)
                        addOval(
                            Rect(
                                left = sx(12f) - holeR,
                                top = sy(12f) - holeR,
                                right = sx(12f) + holeR,
                                bottom = sy(12f) + holeR,
                            ),
                        )
                    }
                    drawPath(filled, color = fillTint)
                }
                drawPath(outer, color = tint, style = st)
                drawCircle(
                    color = tint,
                    radius = w * (3.0f / 24f),
                    center = pt(12f, 12f),
                    style = st,
                )
            }
        }
    }
}

/** one tab of the flat bar: a flat icon, grey until its tab is lit, then light blue on a square of its own */
@Composable
private fun RowScope.MinimalNavTab(
    screen: Screens,
    isSelected: Boolean,
    onItemClick: (Screens, Boolean) -> Unit,
    onDoubleTap: (() -> Unit)?,
) {
    val viewConfiguration = LocalViewConfiguration.current
    val interactionSource = remember { MutableInteractionSource() }
    val lastTap = remember { longArrayOf(0L) }
    val tile by androidx.compose.animation.animateColorAsState(if (isSelected) MinimalNavTileLit else Color.Transparent, tween(200), label = "nav_tile")
    val tint by androidx.compose.animation.animateColorAsState(if (isSelected) MinimalNavAccent else MinimalNavIdle, tween(200), label = "nav_tint")

    Box(
        modifier = Modifier
            .width(60.dp)
            .fillMaxHeight()
            .then(if (isSelected) Modifier.colorInspectTarget(ColorToken.ACCENT) else Modifier)
            .pressBounce(interactionSource, pressedScale = 0.88f)
            .clickable(
                interactionSource = interactionSource,
                indication = RemoteFocus,
                onClick = {
                    tabTapped(lastTap, viewConfiguration.doubleTapTimeoutMillis, onDoubleTap) {
                        onItemClick(screen, isSelected)
                    }
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(MinimalNavTileShape)
                .background(tile),
            contentAlignment = Alignment.Center,
        ) {
            val icon: @Composable () -> Unit = {
                NavBarStrokeIcon(
                    screen = screen,
                    tint = tint,
                    isSelected = isSelected,
                    strokeWidthDp = com.mochyy.mochymusic.ui.theme.AppSizes.iconStrokeWidthDp,
                    size = 25.dp,
                )
            }
            if (screen == Screens.Library) LibraryDownloadIcon { icon() } else icon()
        }
    }
}

/**
 * A tab's tap, or with [onDoubleTap] a second tap close behind the first: the first still goes to
 * the tab at once, the second does [onDoubleTap] instead. [lastTap] holds the time of the one before.
 */
internal fun tabTapped(lastTap: LongArray, doubleTapTimeoutMillis: Long, onDoubleTap: (() -> Unit)?, onTap: () -> Unit) {
    val now = android.os.SystemClock.uptimeMillis()
    if (onDoubleTap != null && now - lastTap[0] < doubleTapTimeoutMillis) {
        lastTap[0] = 0L
        onDoubleTap()
    } else {
        lastTap[0] = now
        onTap()
    }
}

/**
 * One tab of the bar. Its icon swaps to the filled one and brightens as it lights up, and it
 * squishes under a press. [onDoubleTap] is for Search, where two taps open the search field.
 * The Library's icon turns into a download badge while songs download.
 */
@Composable
internal fun RowScope.NavTab(
    screen: Screens,
    isSelected: Boolean,
    onItemClick: (Screens, Boolean) -> Unit,
    onDoubleTap: (() -> Unit)?,
) {
    val viewConfiguration = LocalViewConfiguration.current
    val interactionSource = remember { MutableInteractionSource() }
    val lastTap = remember { longArrayOf(0L) }
    val lit = animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(200),
        label = "nav_tab_lit"
    )

    // Both icons stay loaded, so lighting a tab never shows an empty frame while its filled icon loads.
    val unlitIcon = coil3.compose.rememberAsyncImagePainter(model = screen.iconIdInactive)
    val litIcon = coil3.compose.rememberAsyncImagePainter(model = screen.iconIdActive)
    val iconSize = if (screen == Screens.Home || screen == Screens.Search) 22.dp else 24.dp

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .pressBounce(interactionSource, pressedScale = 0.85f)
            .clickable(
                interactionSource = interactionSource,
                indication = RemoteFocus,
                onClick = {
                    tabTapped(lastTap, viewConfiguration.doubleTapTimeoutMillis, onDoubleTap) {
                        onItemClick(screen, isSelected)
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (screen == Screens.Library) {
            LibraryDownloadIcon { TabIcons(screen, unlitIcon, litIcon, iconSize) { lit.value } }
        } else {
            TabIcons(screen, unlitIcon, litIcon, iconSize) { lit.value }
        }
    }
}

/** a tab's two icons, the filled one fading in over the outline as the tab lights up */
@Composable
private fun TabIcons(
    screen: Screens,
    unlitIcon: androidx.compose.ui.graphics.painter.Painter,
    litIcon: androidx.compose.ui.graphics.painter.Painter,
    iconSize: androidx.compose.ui.unit.Dp,
    lit: () -> Float,
) {
    val scaledIconSize = iconSize * com.mochyy.mochymusic.ui.theme.AppSizes.iconVisualScale
    Box(contentAlignment = Alignment.Center) {
        Icon(
            painter = unlitIcon,
            contentDescription = stringResource(screen.titleId),
            tint = com.mochyy.mochymusic.ui.theme.AppPalette.ink,
            modifier = Modifier
                .size(scaledIconSize)
                .graphicsLayer {
                    alpha = UnlitIconAlpha * (1f - lit())
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                }
        )
        Icon(
            painter = litIcon,
            contentDescription = null,
            tint = com.mochyy.mochymusic.ui.theme.AppPalette.ink,
            modifier = Modifier
                .size(scaledIconSize)
                .graphicsLayer {
                    alpha = lit()
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                }
        )
    }
}
