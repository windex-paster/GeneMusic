// HomeScreen.kt

package com.mochyy.mochymusic.ui.screens

import com.mochyy.mochymusic.ui.component.lookCover
import com.mochyy.mochymusic.ui.theme.CircleShape
import com.mochyy.mochymusic.ui.theme.RoundedCornerShape
import com.mochyy.mochymusic.ui.theme.squarable
import com.mochyy.mochymusic.ui.utils.stableSystemBars
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import com.mochyy.mochymusic.ui.component.GlassState
import com.mochyy.mochymusic.ui.component.glassRoot
import com.mochyy.mochymusic.ui.component.GlassPillBackground
import com.mochyy.mochymusic.ui.component.ProgressiveGlassBackground
import com.mochyy.mochymusic.ui.component.BlurDirection
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.LazyGridPrefetchStrategy
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListPrefetchStrategy
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.em
import com.mochyy.mochymusic.ui.appearance.ColorToken
import com.mochyy.mochymusic.ui.appearance.colorInspectTarget
import com.mochyy.mochymusic.ui.component.BlurEffectCache
import com.mochyy.mochymusic.ui.theme.InterFontFamily
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.graphics.TransformOrigin

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import androidx.compose.animation.core.tween
import com.mochyy.mochymusic.module.catalog.AlbumItem
import com.mochyy.mochymusic.module.catalog.ArtistItem
import com.mochyy.mochymusic.module.catalog.PlaylistItem
import com.mochyy.mochymusic.module.catalog.SongItem
import com.mochyy.mochymusic.module.catalog.WatchEndpoint
import com.mochyy.mochymusic.module.catalog.CatalogItem
import com.mochyy.mochymusic.constants.HomeStyle
import com.mochyy.mochymusic.constants.HomeStyleKey
import com.mochyy.mochymusic.constants.HomeHiddenSectionsKey
import com.mochyy.mochymusic.constants.HomeSectionOrderKey
import com.mochyy.mochymusic.constants.ProfilePicUriKey
import com.mochyy.mochymusic.ui.screens.profiles.rememberProfilePopupAnchor
import com.mochyy.mochymusic.constants.ThumbnailCornerRadius
import com.mochyy.mochymusic.db.entities.Album
import com.mochyy.mochymusic.db.entities.Artist
import com.mochyy.mochymusic.db.entities.LocalItem
import com.mochyy.mochymusic.db.entities.Playlist
import com.mochyy.mochymusic.db.entities.Song
import com.mochyy.mochymusic.extensions.toMediaItem
import com.mochyy.mochymusic.LocalPlayerAwareWindowInsets
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.models.ArtistGroup
import com.mochyy.mochymusic.models.toMediaMetadata
import com.mochyy.mochymusic.playback.queues.ListQueue
import com.mochyy.mochymusic.playback.queues.YouTubeQueue
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.ui.component.ArtistListCard
import com.mochyy.mochymusic.ui.component.BonesHost
import com.mochyy.mochymusic.ui.component.coverTintBackground
import com.mochyy.mochymusic.ui.component.HeroCarousel
import com.mochyy.mochymusic.ui.screens.recap.showRewarpStory
import com.mochyy.mochymusic.ui.screens.recap.showRewrapCard
import com.mochyy.mochymusic.ui.component.SpeedDialSheet
import com.mochyy.mochymusic.ui.screens.library.openLibraryItem
import com.mochyy.mochymusic.ui.component.HomeCardCornerRadius
import com.mochyy.mochymusic.ui.component.HomeCardSpacing
import com.mochyy.mochymusic.ui.component.HomeContentInset
import com.mochyy.mochymusic.ui.component.HomeCardHighlight
import com.mochyy.mochymusic.ui.component.HomeCompactTopBones
import com.mochyy.mochymusic.ui.component.HomeCoverCard
import com.mochyy.mochymusic.ui.component.HomeHopInCard
import com.mochyy.mochymusic.ui.component.HomeTopGlow
import com.mochyy.mochymusic.ui.component.homeRowHeight
import com.mochyy.mochymusic.ui.component.HomeSectionBones
import com.mochyy.mochymusic.ui.component.HeroCarouselBones
import com.mochyy.mochymusic.ui.launch.launchMarkTarget
import com.mochyy.mochymusic.ui.launch.launchRise
import com.mochyy.mochymusic.ui.launch.rememberLaunchHold
import com.mochyy.mochymusic.ui.launch.ReportLaunchHomeComposed
import com.mochyy.mochymusic.ui.component.HomeSectionTitle
import com.mochyy.mochymusic.ui.component.HomeTrackRow
import com.mochyy.mochymusic.ui.component.HomeVideoCard
import com.mochyy.mochymusic.utils.FeedVideoKind
import com.mochyy.mochymusic.utils.HomeVideo
import com.mochyy.mochymusic.utils.rememberEnumPreference
import com.mochyy.mochymusic.viewmodels.HomeCategory
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.flow.drop
import com.mochyy.mochymusic.ui.component.LikedSongsThumbnail
import com.mochyy.mochymusic.ui.component.LocalBottomSheetPageState
import com.mochyy.mochymusic.ui.component.LocalMenuState
import com.mochyy.mochymusic.ui.component.PlaylistThumbnail
import com.mochyy.mochymusic.ui.component.RevealSeenState
import com.mochyy.mochymusic.ui.component.containerTransformSource
import com.mochyy.mochymusic.ui.component.rememberRevealSeenState
import com.mochyy.mochymusic.ui.component.revealOnAppear
import com.mochyy.mochymusic.ui.menu.AlbumMenu
import com.mochyy.mochymusic.ui.menu.ArtistMenu
import com.mochyy.mochymusic.ui.menu.SongMenu
import com.mochyy.mochymusic.ui.menu.YouTubeAlbumMenu
import com.mochyy.mochymusic.ui.menu.YouTubeArtistMenu
import com.mochyy.mochymusic.ui.menu.YouTubePlaylistMenu
import com.mochyy.mochymusic.ui.menu.YouTubeSongMenu
import com.mochyy.mochymusic.ui.utils.SnapLayoutInfoProvider
import com.mochyy.mochymusic.ui.utils.resize
import com.mochyy.mochymusic.utils.joinByBullet
import com.mochyy.mochymusic.utils.rememberPreference
import com.mochyy.mochymusic.viewmodels.CommunityPlaylistItem
import com.mochyy.mochymusic.viewmodels.HomeViewModel
import kotlin.math.min
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.mochyy.mochymusic.ui.component.navigateToTab

sealed class HomeSection(val id: String) {
    data object RecentlyPlayed : HomeSection("recently_played")
    data object MostPlayed : HomeSection("most_played")
    data object History : HomeSection("history")
    data object DontForgetTheseSongs : HomeSection("dont_forget_these_songs")
    data object AccountPlaylists : HomeSection("account_playlists")
    data object Pinned : HomeSection("pinned")
    data object FromTheCommunity : HomeSection("from_the_community")
    data object ArtistList : HomeSection("artist_list")
    data object AllTimeHits : HomeSection("all_time_hits")
    data object LiveShows : HomeSection("live_shows")
    data object MusicVideos : HomeSection("music_videos")
    data object RecommendedForYou : HomeSection("recommended_for_you")
    data class Category(val categoryId: String) : HomeSection("category_$categoryId")

    data class HomePageSection(val index: Int, val title: String) : HomeSection("home_page_section_${index}_$title")
}

/** a Home row that fades and slides up the first time it scrolls into view */
private fun LazyListScope.homeItem(
    key: String,
    revealSeen: RevealSeenState,
    contentType: String,
    content: @Composable () -> Unit,
) {
    item(key = key, contentType = contentType) {
        Box(modifier = Modifier.revealOnAppear(key, revealSeen, cascade = true)) {
            content()
        }
    }
}

// a row scrolling into view prefetches 2 cards by default, but 3 to 4 are showing, so the rest composed in the frame that revealed them
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun rememberCardRowState(): LazyListState =
    rememberLazyListState(prefetchStrategy = remember { LazyListPrefetchStrategy(nestedPrefetchItemCount = 4) })

// same for the song grids, which show about two columns of three rows
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun rememberTrackGridState(): LazyGridState =
    rememberLazyGridState(prefetchStrategy = remember { LazyGridPrefetchStrategy(nestedPrefetchItemCount = 6) })

/** a horizontally scrolling row of cards, lined up with the section title. cards cascade in once. */
@Composable
private fun <T> HomeCardRow(
    rowKey: String,
    items: List<T>,
    revealSeen: RevealSeenState,
    key: (T) -> Any,
    content: @Composable (T) -> Unit,
) {
    LazyRow(
        state = rememberCardRowState(),
        contentPadding = PaddingValues(horizontal = HomeContentInset),
        horizontalArrangement = Arrangement.spacedBy(HomeCardSpacing),
    ) {
        itemsIndexed(
            items = items,
            key = { _, item -> key(item) },
            contentType = { _, _ -> rowKey },
        ) { index, item ->
            Box(
                modifier = Modifier.revealOnAppear(
                    key = "$rowKey/${key(item)}",
                    seenState = revealSeen,
                    delayMillis = min(index, 4) * 60,
                )
            ) {
                content(item)
            }
        }
    }
}

/** the paged "list" and "Rank" sections: columns of three song rows */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun <T> HomeTrackGrid(
    items: List<T>,
    state: LazyGridState,
    rowSpacing: Dp,
    columnWidth: Dp,
    key: (Int, T) -> Any,
    content: @Composable (index: Int, item: T) -> Unit,
) {
    val rows = min(3, items.size)
    val snapLayoutInfoProvider = remember(state) {
        SnapLayoutInfoProvider(lazyGridState = state, positionInLayout = { _, _ -> 0f })
    }
    LazyHorizontalGrid(
        state = state,
        rows = GridCells.Fixed(rows),
        flingBehavior = rememberSnapFlingBehavior(snapLayoutInfoProvider),
        contentPadding = PaddingValues(horizontal = HomeContentInset),
        horizontalArrangement = Arrangement.spacedBy(39.dp),
        verticalArrangement = Arrangement.spacedBy(rowSpacing),
        modifier = Modifier
            .fillMaxWidth()
            .height(homeRowHeight() * rows + rowSpacing * (rows - 1)),
    ) {
        itemsIndexed(
            items = items,
            key = key,
            contentType = { _, _ -> "home_track_grid" },
        ) { index, item ->
            Box(modifier = Modifier.width(columnWidth)) {
                content(index, item)
            }
        }
    }
}

/** the listen now and hop in tops: room for the top bar, then the section over a glow of its own covers' colours */
@Composable
private fun HomeCompactTop(
    glowCoverUrls: List<String>,
    glowVisibility: () -> Float,
    belowWave: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val topInset = WindowInsets.stableSystemBars.asPaddingValues().calculateTopPadding()
    Box {
        // outside the launch rise, so the glow never slides down off the top edge while the intro plays;
        // under the wave it isn't at the top any more, so there's no glow
        HomeTopGlow(
            coverUrls = if (belowWave) emptyList() else glowCoverUrls,
            depth = topInset + 150.dp,
            visibility = glowVisibility,
            modifier = Modifier.matchParentSize(),
        )
        Column(modifier = Modifier.launchRise(order = 1)) {
            // the wave above already keeps clear of the status bar and the header
            Spacer(Modifier.height(if (belowWave) 8.dp else topInset + 78.dp))
            content()
            Spacer(Modifier.height(34.dp))
        }
    }
}

private val HomeCardShape by squarable { RoundedCornerShape(HomeCardCornerRadius) }
private val CommunityThumbShape by squarable { RoundedCornerShape(12.dp) }
private val CommunityCardScrim = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        Color.Transparent,
        Color.Black.copy(alpha = 0.7f),
        Color.Black.copy(alpha = 0.9f),
    )
)

@Composable
fun CommunityPlaylistCard(
    item: CommunityPlaylistItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tintCovers = remember(item.songs) { item.songs.take(3).mapNotNull { it.thumbnail } }

    Card(
        modifier = modifier
            .width(276.dp)
            .height(344.dp)
            .containerTransformSource("playlist-${item.playlist.id}", coverUrl = item.playlist.thumbnail)
            .clip(HomeCardShape),
        shape = HomeCardShape,
        onClick = onClick
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .coverTintBackground(tintCovers, seed = item.playlist.id)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = 35f
                            scaleX = 1.3f
                            scaleY = 1.3f
                            translationX = 40.dp.toPx()
                            translationY = -30.dp.toPx()
                        }
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxSize()
                            .wrapContentSize(Alignment.Center)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item.songs.take(3).forEach { song ->
                                AsyncImage(
                                    model = song.thumbnail.resize(256, 256),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.lookCover()
                                        .size(84.dp)
                                        .clip(CommunityThumbShape)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item.songs.drop(3).take(2).forEach { song ->
                                AsyncImage(
                                    model = song.thumbnail.resize(256, 256),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.lookCover()
                                        .size(84.dp)
                                        .clip(CommunityThumbShape)
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(brush = CommunityCardScrim)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 24.dp, bottom = 28.dp, end = 16.dp, top = 16.dp)
            ) {
                Text(
                    text = item.playlist.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(
                    text = item.playlist.songCountText ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AllTimeHitsCard(
    item: CatalogItem,
    modifier: Modifier = Modifier,
) {
    val artistName = when (item) {
        is SongItem -> item.artists.joinToString(", ") { it.name }
        is AlbumItem -> item.artists?.joinToString(", ") { it.name } ?: ""
        is ArtistItem -> item.title
        is PlaylistItem -> item.author?.name ?: ""
    }

    Box(
        modifier = modifier
            .height(160.dp)
            .clip(RoundedCornerShape(HomeCardCornerRadius))
    ) {
        AsyncImage(
            model = item.thumbnail?.resize(320, 320),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.lookCover().fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                    )
                )
        )
        Text(
            text = artistName,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
private val HomeMarkWidth = 31.dp
private val HomeMarkHeight = 34.dp
private val HomeTopBarRise = 16.dp

// home before the player service is up, the top bar, hero and bones in exactly the same places so the swap to the real thing can't be seen
@Composable
private fun HomeShell() {
    val homeStyle by rememberEnumPreference(HomeStyleKey, defaultValue = HomeStyle.MOCHYY)
    val profilePicUri by rememberPreference(ProfilePicUriKey, "")
    val profileImageUrl = profilePicUri
        .takeIf { it.isNotBlank() }
        ?.let { if (it.contains("://")) it else "file://$it" }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (homeStyle == HomeStyle.MOCHYY) {
                HeroCarouselBones(modifier = Modifier.launchRise(order = 1))
            } else {
                Spacer(Modifier.height(WindowInsets.stableSystemBars.asPaddingValues().calculateTopPadding() + 82.dp))
                BonesHost(modifier = Modifier.launchRise(order = 1)) {
                    HomeCompactTopBones(isHopIn = homeStyle == HomeStyle.HOP_IN)
                }
                Spacer(Modifier.height(34.dp))
            }
            BonesHost(modifier = Modifier.launchRise(order = 2)) {
                repeat(2) {
                    HomeSectionBones()
                    Spacer(modifier = Modifier.height(34.dp))
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = WindowInsets.stableSystemBars.asPaddingValues().calculateTopPadding() + 14.dp,
                    bottom = 16.dp,
                    start = HomeContentInset,
                    end = 30.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = com.mochyy.mochymusic.ui.component.geneMarkPainter(),
                contentDescription = "Gene",
                tint = androidx.compose.ui.graphics.Color.Unspecified,
                modifier = Modifier
                    .launchMarkTarget()
                    .size(HomeMarkWidth, HomeMarkHeight)
            )
            Box(
                modifier = Modifier
                    .launchRise(order = 0, distance = HomeTopBarRise)
                    .height(44.dp),
                contentAlignment = Alignment.Center
            ) {
                if (profileImageUrl != null) {
                    AsyncImage(
                        model = profileImageUrl,
                        placeholder = painterResource(R.drawable.person),
                        error = painterResource(R.drawable.person),
                        contentDescription = stringResource(R.string.profile_label),
                        modifier = Modifier.lookCover()
                            .size(36.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.person),
                            contentDescription = stringResource(R.string.profile_label),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val bottomSheetPageState = LocalBottomSheetPageState.current
    val playerBottomSheetState = com.mochyy.mochymusic.ui.component.LocalPlayerBottomSheetState.current
    // the player service comes up a beat after the first frame; Home's skeleton doesn't wait for it
    val playerConnection = LocalPlayerConnection.current ?: run {
        HomeShell()
        return
    }
    val haptic = LocalHapticFeedback.current

    // read only where they're used inside each card, track row and the hero, never out here, a play or pause used to recompose the whole of home and hitched mid scroll
    val isPlayingState = playerConnection.isEffectivelyPlaying.collectAsState()
    val mediaMetadataState = playerConnection.mediaMetadata.collectAsState()
    // handed to the cards as a lambda so only the active cover's indicator reads it
    val isPlayingNow: () -> Boolean = remember(isPlayingState) { { isPlayingState.value } }

    val forgottenFavorites by viewModel.forgottenFavorites.collectAsState()
    val keepListening by viewModel.keepListening.collectAsState()
    val accountPlaylists by viewModel.accountPlaylists.collectAsState()
    val localPlaylists by viewModel.localPlaylists.collectAsState()
    val libraryArtists by viewModel.libraryArtists.collectAsState()
    // playlists the user made (or imported), put forward in the hero; Play loads and queues them
    val heroScope = rememberCoroutineScope()
    val playlistPicks = remember(localPlaylists) {
        localPlaylists.orEmpty()
            .filter { it.playlist.isEditable && it.songCount > 0 && it.id != "liked" }
            .shuffled()
            .take(2)
            .map { playlist ->
                com.mochyy.mochymusic.ui.component.PlaylistPickItem(
                    id = playlist.id,
                    name = playlist.playlist.name,
                    thumbnailUrl = playlist.playlist.thumbnailUrl ?: playlist.thumbnails.firstOrNull(),
                ) {
                    heroScope.launch(Dispatchers.IO) {
                        val songs = viewModel.database.playlistSongs(playlist.id).first()
                            .sortedBy { it.map.position }
                            .map { it.song.toMediaItem() }
                        if (songs.isEmpty()) return@launch
                        withContext(Dispatchers.Main) {
                            playerConnection.playQueue(
                                ListQueue(
                                    title = playlist.playlist.name,
                                    items = songs,
                                    playlistId = playlist.id,
                                    disableShuffle = playlist.playlist.mixItEnabled,
                                )
                            )
                        }
                    }
                }
            }
    }
    // a new install's hero, what was just imported or else a song from each artist picked in onboarding, or the artists themselves if their songs couldn't be fetched
    val starterSongs by viewModel.starterSongs.collectAsState()
    val starterItems = remember(localPlaylists, libraryArtists, starterSongs) {
        val imported = localPlaylists.orEmpty()
            .filter { it.songCount > 0 && it.id != "liked" }
            .take(5)
            .map {
                com.mochyy.mochymusic.ui.component.StarterItem(
                    kind = com.mochyy.mochymusic.ui.component.StarterItem.Kind.Playlist,
                    id = it.id,
                    title = it.playlist.name,
                    detail = "${it.songCount} songs",
                    thumbnailUrl = it.thumbnails.firstOrNull() ?: it.playlist.thumbnailUrl,
                )
            }
        val songs = starterSongs
        imported.ifEmpty {
            when {
                // still being asked for; the hero holds its bones meanwhile
                songs == null -> emptyList()
                songs.isNotEmpty() -> songs.map {
                    com.mochyy.mochymusic.ui.component.StarterSongItem(it.song, it.artistName, it.artistThumbnail)
                }
                else -> libraryArtists.map {
                    com.mochyy.mochymusic.ui.component.StarterItem(
                        kind = com.mochyy.mochymusic.ui.component.StarterItem.Kind.Artist,
                        id = it.id,
                        title = it.artist.name,
                        detail = "",
                        thumbnailUrl = it.artist.thumbnailUrl,
                    )
                }
            }
        }
    }
    val homePage by viewModel.homePage.collectAsState()
    val userRecommendedSongs by viewModel.userRecommendedSongs.collectAsState()
    val promotedHomeSectionIndex by viewModel.promotedHomeSectionIndex.collectAsState()
    val dailyDiscover by viewModel.dailyDiscover.collectAsState()
    val similarRecommendations by viewModel.similarRecommendations.collectAsState()
    val communityPlaylists by viewModel.communityPlaylists.collectAsState()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsState()
    val mostPlayedSongsForHome by viewModel.mostPlayedSongsForHome.collectAsState()
    val recentHistorySongs by viewModel.recentHistorySongs.collectAsState()
    val artistListItems by viewModel.artistListItems.collectAsState()
    val allTimeHits by viewModel.allTimeHits.collectAsState()
    val liveRow by viewModel.liveRow.collectAsState()
    val musicVideoRow by viewModel.musicVideoRow.collectAsState()
    val feedVideoKinds by viewModel.feedVideoKinds.collectAsState()
    val feedVideoRows by viewModel.feedVideoRows.collectAsState()
    val homeCategories by viewModel.homeCategories.collectAsState()
    val activeHomeServiceName by viewModel.activeHomeServiceName.collectAsState()

    val speedDialItems by viewModel.speedDialItems.collectAsState()
    val pinnedItems by viewModel.pinnedItems.collectAsState()
    val lastPlayedSong by viewModel.lastPlayedSong.collectAsState()

    val isLoading: Boolean by viewModel.isLoading.collectAsState()
    val isLoadingMore by viewModel.isLoadingMore.collectAsState()
    val catalogAvailable by com.mochyy.mochymusic.backend.CatalogBackend.isAvailable.collectAsState()
    // keeplistening stays null until the first local load lands, and right after a launch home shows its bones through the intro and reveals its content after
    val launchHold = rememberLaunchHold()
    val waveViewModel: com.mochyy.mochymusic.ui.screens.wave.WaveViewModel = hiltViewModel()
    ReportLaunchHomeComposed()
    val isFirstLoad = isLoading || keepListening == null || launchHold
    val revealSeen = rememberRevealSeenState()

    // the gacha's reel, songs you play most, favourites you've drifted from, recommendations and recent plays mixed together, only ones with a cover so the reel nevr shows a blank
    val gachaPool = remember(mostPlayedSongsForHome, forgottenFavorites, dailyDiscover, recentHistorySongs, keepListening) {
        buildList {
            mostPlayedSongsForHome?.forEach { add(it.toMediaMetadata()) }
            forgottenFavorites?.forEach { add(it.toMediaMetadata()) }
            dailyDiscover?.forEach { discover -> (discover.recommendation as? SongItem)?.let { add(it.toMediaMetadata()) } }
            recentHistorySongs?.forEach { add(it.toMediaMetadata()) }
            keepListening?.filterIsInstance<Song>()?.forEach { add(it.toMediaMetadata()) }
        }
            .filter { !it.thumbnailUrl.isNullOrEmpty() }
            .distinctBy { it.id }
    }

    val startListeningGridState = rememberTrackGridState()
    val quickPicksLazyGridState = rememberTrackGridState()
    val recommendedForYouGridState = rememberTrackGridState()
    val forgottenFavoritesLazyGridState = rememberTrackGridState()
    val homeStyle by rememberEnumPreference(HomeStyleKey, defaultValue = HomeStyle.MOCHYY)
    val waveEntries by waveViewModel.entries.collectAsState()
    // the halftone particle cloud always heads Home; wave controls inside WaveCard show only when Yandex Music is on
    val showWave = !launchHold
    val waveOnTop = showWave && homeStyle != HomeStyle.MOCHYY
    val showTopCharts = remember(launchHold, waveEntries) {
        if (launchHold) false
        else waveViewModel.chartModule()?.let { waveViewModel.isOn(it) } == true
    }

    val startListeningSongs = remember(keepListening, recentHistorySongs, mostPlayedSongsForHome, forgottenFavorites) {
        buildList<Song> {
            keepListening?.filterIsInstance<Song>()?.forEach { add(it) }
            recentHistorySongs?.forEach { add(it) }
            mostPlayedSongsForHome?.forEach { add(it) }
            forgottenFavorites?.forEach { add(it) }
        }
            .distinctBy { it.id }
            .take(18)
    }

    val hopInLocalItems = remember(recentlyPlayed, keepListening, localPlaylists, mostPlayedSongsForHome) {
        buildList<LocalItem> {
            recentlyPlayed?.forEach { add(it) }
            keepListening?.forEach { add(it) }
            localPlaylists?.filter { it.songCount > 0 }?.forEach { add(it) }
            mostPlayedSongsForHome?.forEach { add(it) }
        }
            .distinctBy { "${it.javaClass.simpleName}_${it.id}" }
            .take(6)
    }

    val accountName by viewModel.accountName.collectAsState()
    val accountImageUrl by viewModel.accountImageUrl.collectAsState()
    val profilePicUri by rememberPreference(ProfilePicUriKey, "")
    val homeSectionOrder by rememberPreference(HomeSectionOrderKey, "")
    val homeHiddenSections by rememberPreference(HomeHiddenSectionsKey, "")

    val localProfileImageUrl = profilePicUri
        .takeIf { it.isNotBlank() }
        ?.let { if (it.contains("://")) it else "file://$it" }
    val profileImageUrl = localProfileImageUrl ?: accountImageUrl
    val context = LocalContext.current
    val profileImageRequest = remember(context, profileImageUrl) {
        profileImageUrl?.let { imageUrl ->
            ImageRequest.Builder(context)
                .data(imageUrl)
                .diskCachePolicy(CachePolicy.ENABLED)
                .diskCacheKey(imageUrl)
                .build()
        }
    }


    val scope = rememberCoroutineScope()

    val lazylistState = rememberLazyListState()

    val appearance = com.mochyy.mochymusic.ui.appearance.LocalGeneAppearance.current
    val carouselHeightDp = com.mochyy.mochymusic.ui.component.heroHeight()
    val collapseDistancePx = with(LocalDensity.current) {
        if (homeStyle == HomeStyle.MOCHYY && appearance.homeHeroStyle != "NONE") carouselHeightDp.coerceAtLeast(140.dp).toPx() else 140.dp.toPx()
    }

    val firstItemScrollOffset by remember(collapseDistancePx) {
        derivedStateOf {
            if (lazylistState.firstVisibleItemIndex == 0) {
                lazylistState.firstVisibleItemScrollOffset.toFloat()
            } else {
                collapseDistancePx
            }
        }
    }
    val heroScrollProgress by remember(collapseDistancePx) {
        derivedStateOf {
            (firstItemScrollOffset / collapseDistancePx).coerceIn(0f, 1f)
        }
    }

    val heroScrollProgressProvider = remember { { heroScrollProgress } }
    // the compact tops' cover glow fades out as the list scrolls up under the top bar
    val topGlowVisibility = remember { { 1f - heroScrollProgress } }
    // the glass layer only switches on or off once, so reading the raw progress would redraw the list on every scroll frame
    val heroGlassActive = remember { derivedStateOf { heroScrollProgress > 0f } }

    // home's own entry, the one a tap on its tab flags, following the current entry recomposed all of home on every navigation in the heavy first frame of a page opening
    val backStackEntry = androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner.current
        as? androidx.navigation.NavBackStackEntry
    val scrollToTop = remember(backStackEntry) {
        backStackEntry?.savedStateHandle?.getStateFlow("scrollToTop", false)
    }?.collectAsState()

    LaunchedEffect(scrollToTop?.value) {
        if (scrollToTop?.value == true) {
            lazylistState.animateScrollToItem(0)
            backStackEntry?.savedStateHandle?.set("scrollToTop", false)
        }
    }

    LaunchedEffect(Unit) {
        // keyed on the page token as well as the scroll position, a short feed never scrolls so when a fresh token replaced the stale one nothing asked for the next page and home stopped affter a section or two
        snapshotFlow {
            val layoutInfo = lazylistState.layoutInfo
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            homePage?.continuation?.takeIf { lastVisibleIndex >= layoutInfo.totalItemsCount - 3 }
        }
            .distinctUntilChanged()
            .collect { continuation ->
                if (continuation != null) viewModel.loadMoreYouTubeItems(continuation)
            }
    }

    NetworkReload(
        onReload = viewModel::refresh
    )

    // no pull to refresh, home refreshes itself from what you play, the view model follows the player for skips and decides whether a refresh is due when the player is closed or home comes back
    LaunchedEffect(playerConnection) { viewModel.attachPlayer(playerConnection) }
    LaunchedEffect(playerBottomSheetState) {
        val sheet = playerBottomSheetState ?: return@LaunchedEffect
        snapshotFlow { sheet.isExpanded }
            .distinctUntilChanged()
            .drop(1)
            .collect { expanded -> if (!expanded) viewModel.onListeningBreak() }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onListeningBreak() }

    val playSong: (Song) -> Unit = { song ->
        if (song.id == mediaMetadataState.value?.id) {
            playerConnection.togglePlayPause()
        } else {
            playerConnection.playQueue(YouTubeQueue.radio(song.toMediaMetadata()))
        }
    }
    val showSongMenu: (Song) -> Unit = { song ->
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        menuState.show {
            SongMenu(originalSong = song, navController = navController, onDismiss = menuState::dismiss)
        }
    }
    val openLocalPlaylist: (String) -> Unit = { id ->
        if (id == "liked") navController.navigate("auto_playlist/liked") else navController.navigate("local_playlist/$id")
    }

    // every square card on Home that comes from the library
    val localItemCard: @Composable (LocalItem) -> Unit = { localItem ->
        val (onClick, onLongClick) = when (localItem) {
            is Song -> Pair<() -> Unit, () -> Unit>({ playSong(localItem) }, { showSongMenu(localItem) })
            is Album -> Pair<() -> Unit, () -> Unit>(
                { navController.navigate("album/${localItem.id}") },
                {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    menuState.show {
                        AlbumMenu(originalAlbum = localItem, navController = navController, onDismiss = menuState::dismiss)
                    }
                }
            )
            is Artist -> Pair<() -> Unit, () -> Unit>(
                { navController.navigate("artist/${localItem.id}") },
                {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    menuState.show {
                        ArtistMenu(originalArtist = localItem, coroutineScope = scope, onDismiss = menuState::dismiss)
                    }
                }
            )
            is Playlist -> Pair<() -> Unit, () -> Unit>(
                { openLocalPlaylist(localItem.id) },
                { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
            )
        }
        val playlist = localItem as? Playlist
        HomeCoverCard(
            title = localItem.title,
            subtitle = when (localItem) {
                is Song -> localItem.artists.joinToString(", ") { it.name }
                is Album -> localItem.artists.joinToString(", ") { it.name }
                is Playlist -> pluralStringResource(R.plurals.n_song, localItem.songCount, localItem.songCount)
                is Artist -> null
            },
            // a library playlist's own thumbnailUrl is always null; its covers live in thumbnails
            thumbnailUrl = playlist?.thumbnails?.firstOrNull() ?: localItem.thumbnailUrl,
            circular = localItem is Artist,
            isActive = when (localItem) {
                is Song -> localItem.id == mediaMetadataState.value?.id
                is Album -> localItem.id == mediaMetadataState.value?.album?.id
                else -> false
            },
            isPlaying = isPlayingNow,
            sharedElementKey = when (localItem) {
                is Album -> "album-${localItem.id}"
                is Playlist -> "playlist-${localItem.id}"
                else -> null
            },
            cover = when {
                playlist == null -> null
                playlist.id == "liked" -> { size ->
                    LikedSongsThumbnail(size = size, shape = RoundedCornerShape(HomeCardCornerRadius))
                }
                else -> { size ->
                    PlaylistThumbnail(
                        thumbnails = playlist.thumbnails,
                        size = size,
                        shape = RoundedCornerShape(HomeCardCornerRadius),
                        placeHolder = {
                            Icon(
                                painter = painterResource(R.drawable.queue_music),
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(size / 3)
                            )
                        },
                    )
                }
            },
            modifier = Modifier.combinedClickable(
                interactionSource = null,
                indication = HomeCardHighlight,
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        )
    }

    // the same card for anything that came from youtube, shown over whatever sheet is up so a speed dial tile's menu goes back to the speed dial
    val showYtItemMenu: (CatalogItem) -> Unit = { item ->
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        menuState.show {
            when (item) {
                is SongItem -> YouTubeSongMenu(
                    song = item,
                    navController = navController,
                    onDismiss = menuState::dismiss
                )
                is AlbumItem -> YouTubeAlbumMenu(
                    albumItem = item,
                    navController = navController,
                    onDismiss = menuState::dismiss
                )
                is ArtistItem -> YouTubeArtistMenu(
                    artist = item,
                    onDismiss = menuState::dismiss
                )
                is PlaylistItem -> YouTubePlaylistMenu(
                    playlist = item,
                    coroutineScope = scope,
                    onDismiss = menuState::dismiss,
                    onImportedPlaylist = { playlistId ->
                        navController.navigate("local_playlist/$playlistId")
                    }
                )
            }
        }
    }

    // the year's story leads the hero from the 1st of december to the 6th of january, and opens from it
    val rewrapCard = com.mochyy.mochymusic.ui.component.rememberRewrapHero()

    // the speed dial's covers for the hero card, and the sheet it summons
    val speedDialCovers = remember(speedDialItems) {
        speedDialItems.mapNotNull { it.thumbnail?.takeIf(String::isNotEmpty) }.distinct().take(16)
    }
    val speedDialOwner = accountName.takeUnless { it.isBlank() || it == "Guest" }
    val openSpeedDial: () -> Unit = {
        menuState.show(fullBleed = true) {
            SpeedDialSheet(
                items = viewModel.speedDialItems,
                pinnedItems = viewModel.pinnedItems,
                ownerName = speedDialOwner,
                avatarUrl = profileImageUrl,
                onOpen = { item ->
                    menuState.dismissAll()
                    openLibraryItem(item, navController, playerConnection)
                },
                onMenu = showYtItemMenu,
                onDismiss = menuState::dismissAll,
            )
        }
    }

    val ytItemCard: @Composable (CatalogItem) -> Unit = { item ->
        HomeCoverCard(
            title = item.title,
            subtitle = when (item) {
                is SongItem -> item.artists.joinToString(", ") { it.name }
                is AlbumItem -> joinByBullet(item.artists?.joinToString(", ") { it.name }, item.year?.toString())
                is ArtistItem -> null
                is PlaylistItem -> joinByBullet(item.author?.name, item.songCountText)
            },
            thumbnailUrl = item.thumbnail,
            circular = item is ArtistItem,
            isActive = item.id in listOf(mediaMetadataState.value?.album?.id, mediaMetadataState.value?.id),
            isPlaying = isPlayingNow,
            sharedElementKey = when (item) {
                is AlbumItem -> "album-${item.id}"
                is PlaylistItem -> "playlist-${item.id}"
                else -> null
            },
            modifier = Modifier.combinedClickable(
                interactionSource = null,
                indication = HomeCardHighlight,
                onClick = {
                    when (item) {
                        is SongItem -> playerConnection.playQueue(
                            YouTubeQueue.forSong(item.endpoint, item.toMediaMetadata())
                        )
                        is AlbumItem -> navController.navigate("album/${item.id}")
                        is ArtistItem -> navController.navigate("artist/${item.id}")
                        is PlaylistItem -> when {
                            item.id == "liked" -> navController.navigate("auto_playlist/liked")
                            // a pinned library playlist keeps its local id but has no author
                            item.author?.name == "Local Playlist" || item.id.startsWith("LP") -> navController.navigate("local_playlist/${item.id}")
                            else -> navController.navigate("online_playlist/${item.id}")
                        }
                    }
                },
                onLongClick = { showYtItemMenu(item) }
            ),
        )
    }

    // the wide banner for every video row, a video plays as a video and the player shows it unless that's switched off in general settings
    val videoCard: @Composable (HomeVideo, Dp) -> Unit = { video, width ->
        HomeVideoCard(
            title = video.title,
            subtitle = video.subtitle,
            videoId = video.item.id,
            fallbackThumbnailUrl = video.item.thumbnail,
            width = width,
            isActive = video.item.id == mediaMetadataState.value?.id,
            isPlaying = isPlayingNow,
            modifier = Modifier.combinedClickable(
                interactionSource = null,
                indication = HomeCardHighlight,
                onClick = {
                    if (video.item.id == mediaMetadataState.value?.id) {
                        playerConnection.togglePlayPause()
                    } else {
                        playerConnection.playQueue(
                            YouTubeQueue.forSong(video.item.endpoint, video.item.toMediaMetadata())
                        )
                    }
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    menuState.show {
                        YouTubeSongMenu(
                            song = video.item,
                            navController = navController,
                            onDismiss = menuState::dismiss
                        )
                    }
                },
            ),
        )
    }

    // each row's card is written once up here and passed straight in, a fresh lambda at the call site makes evry composed card recompose whenever the feed list updates
    val communityCard: @Composable (CommunityPlaylistItem) -> Unit = { item ->
        CommunityPlaylistCard(
            item = item,
            onClick = { navController.navigate("online_playlist/${item.playlist.id}") }
        )
    }

    val artistGroupCard: @Composable (ArtistGroup) -> Unit = { group ->
        ArtistListCard(
            group = group,
            onClick = {
                group.artistId?.let {
                    com.mochyy.mochymusic.utils.ArtistPageCache.putPicks(it, group)
                    navController.navigate("artist/$it/similar")
                }
            },
            onItemClick = { item ->
                when (item) {
                    is SongItem -> playerConnection.playQueue(
                        YouTubeQueue.forSong(item.endpoint, item.toMediaMetadata())
                    )
                    is AlbumItem -> navController.navigate("album/${item.id}")
                    is PlaylistItem -> navController.navigate("online_playlist/${item.id}")
                    else -> {}
                }
            }
        )
    }

    val hitsCard: @Composable (CatalogItem) -> Unit = { item ->
        AllTimeHitsCard(
            item = item,
            modifier = Modifier
                .width(160.dp)
                .combinedClickable(
                    onClick = {
                        when (item) {
                            is SongItem -> playerConnection.playQueue(
                                YouTubeQueue.forSong(item.endpoint, item.toMediaMetadata())
                            )
                            is AlbumItem -> navController.navigate("album/${item.id}")
                            is ArtistItem -> navController.navigate("artist/${item.id}")
                            is PlaylistItem -> navController.navigate("online_playlist/${item.id}")
                        }
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                )
        )
    }

    // the song rows of the paged grids: Most Played numbers them, History and Don't Forget don't
    val rankedTrackRow: @Composable (Int, Song) -> Unit = { index, song ->
        HomeTrackRow(
            thumbnailUrl = song.song.thumbnailUrl,
            songId = song.id,
            title = song.song.title,
            subtitle = song.artists.joinToString(", ") { it.name },
            isActive = song.id == mediaMetadataState.value?.id,
            isPlaying = isPlayingNow,
            rank = index + 1,
            onClick = { playSong(song) },
            onLongClick = { showSongMenu(song) },
            onMoreClick = { showSongMenu(song) },
        )
    }

    val trackRow: @Composable (Int, Song) -> Unit = { _, song ->
        HomeTrackRow(
            thumbnailUrl = song.song.thumbnailUrl,
            songId = song.id,
            title = song.song.title,
            subtitle = song.artists.joinToString(", ") { it.name },
            isActive = song.id == mediaMetadataState.value?.id,
            isPlaying = isPlayingNow,
            onClick = { playSong(song) },
            onLongClick = { showSongMenu(song) },
            onMoreClick = { showSongMenu(song) },
        )
    }

    val homeSections by remember {
        derivedStateOf {
            val list = mutableListOf<HomeSection>()

            // the recommendation rows are dealt out between home's own rows the way apple music and spotify mix because you like shelves in with your history
            val categories = homeCategories.orEmpty()
            var nextCategory = 0
            fun addCategories(count: Int = 1) = repeat(count) {
                categories.getOrNull(nextCategory)?.let {
                    list.add(HomeSection.Category(it.id))
                    nextCategory++
                }
            }

            if (pinnedItems.isNotEmpty()) list.add(HomeSection.Pinned)
            if (userRecommendedSongs.isNotEmpty()) list.add(HomeSection.RecommendedForYou)
            if (mostPlayedSongsForHome?.isNotEmpty() == true) list.add(HomeSection.MostPlayed)
            addCategories()
            if (communityPlaylists?.isNotEmpty() == true) list.add(HomeSection.FromTheCommunity)
            if (recentHistorySongs?.isNotEmpty() == true) list.add(HomeSection.History)
            addCategories()
            // the two video banners sit apart, so the big frames break the feed up instead of piling up
            if (liveRow?.isNotEmpty() == true) list.add(HomeSection.LiveShows)
            addCategories()
            if (artistListItems?.isNotEmpty() == true) list.add(HomeSection.ArtistList)
            addCategories()
            if (accountPlaylists?.isNotEmpty() == true || localPlaylists?.isNotEmpty() == true) list.add(HomeSection.AccountPlaylists)
            addCategories()
            if (forgottenFavorites?.isNotEmpty() == true) list.add(HomeSection.DontForgetTheseSongs)
            addCategories()
            if (musicVideoRow?.isNotEmpty() == true) list.add(HomeSection.MusicVideos)
            addCategories(categories.size)

            // youtube's live and video shelves sit in the rows above, and its speed dial behind the hero when there is one
            val homePageSections = homePage?.sections.orEmpty()
                .mapIndexed { index, section -> index to section }
                .filter { (index, section) ->
                    index != promotedHomeSectionIndex &&
                        feedVideoKinds[index] != FeedVideoKind.Live && feedVideoKinds[index] != FeedVideoKind.MusicVideos &&
                        !(section.isSpeedDial && homeStyle == HomeStyle.MOCHYY)
                }
            homePageSections.firstOrNull()?.let { (index, section) -> list.add(HomeSection.HomePageSection(index, section.title)) }
            if (allTimeHits?.isNotEmpty() == true) list.add(HomeSection.AllTimeHits)
            homePageSections.drop(1).forEach { (index, section) ->
                list.add(HomeSection.HomePageSection(index, section.title))
            }

            applyHomeLayout(list, homeSectionOrder, homeHiddenSections)
        }
    }

    val visibleHomeSlots = remember(appearance.homeSectionsOrder, appearance.homeSectionsHidden) {
        val hidden = com.mochyy.mochymusic.ui.appearance.homeHiddenSet(appearance.homeSectionsHidden)
        com.mochyy.mochymusic.ui.appearance.normalizedHomeSectionsOrder(appearance.homeSectionsOrder).filterNot { it in hidden }
    }
    val isEditingHomeSections = com.mochyy.mochymusic.ui.appearance.AppearanceEditorController.isOpen &&
        com.mochyy.mochymusic.ui.appearance.AppearanceEditorController.activeCategory == com.mochyy.mochymusic.ui.appearance.AppearanceCategory.HOME &&
        com.mochyy.mochymusic.ui.appearance.AppearanceEditorController.homeSubTabId == "sections"

    fun mutateHomeSlotOrder(fromSlot: String, delta: Int) {
        val mutate = com.mochyy.mochymusic.ui.appearance.AppearanceEditorController.onLiveDraftMutate ?: return
        val fullOrder = com.mochyy.mochymusic.ui.appearance.normalizedHomeSectionsOrder(appearance.homeSectionsOrder).toMutableList()
        val idx = fullOrder.indexOf(fromSlot)
        val target = idx + delta
        if (idx >= 0 && target in fullOrder.indices) {
            fullOrder[idx] = fullOrder[target]
            fullOrder[target] = fromSlot
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            mutate(appearance.withHome { copy(sectionsOrder = fullOrder.joinToString(",")) }, "home_sections_order")
        }
    }

    fun hideHomeSlotFromPreview(slotId: String) {
        val mutate = com.mochyy.mochymusic.ui.appearance.AppearanceEditorController.onLiveDraftMutate ?: return
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        mutate(com.mochyy.mochymusic.ui.appearance.toggleHomeSectionVisibility(appearance, slotId), null)
    }

    LaunchedEffect(mostPlayedSongsForHome) {
        quickPicksLazyGridState.scrollToItem(0)
    }

    LaunchedEffect(forgottenFavorites) {
        forgottenFavoritesLazyGridState.scrollToItem(0)
    }

    val baseTypography = MaterialTheme.typography
    val homeTypography = remember(baseTypography) {
        val tightenSp = 0.6f
        fun tighten(style: androidx.compose.ui.text.TextStyle) =
            style.copy(letterSpacing = (style.letterSpacing.value - tightenSp).sp)
        baseTypography.copy(
            titleLarge = tighten(baseTypography.titleLarge),
            titleMedium = tighten(baseTypography.titleMedium),
            titleSmall = tighten(baseTypography.titleSmall),
            bodyLarge = tighten(baseTypography.bodyLarge),
            bodyMedium = tighten(baseTypography.bodyMedium),
            bodySmall = tighten(baseTypography.bodySmall),
            labelLarge = tighten(baseTypography.labelLarge),
            labelMedium = tighten(baseTypography.labelMedium),
            labelSmall = tighten(baseTypography.labelSmall),
        )
    }

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        shapes = MaterialTheme.shapes,
        typography = homeTypography,
    ) {
    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopStart
        ) {
            // a song column is 304 of 401 in the Figma, so the next one peeks in from the edge
            val trackColumnWidth = if (maxWidth * 0.475f >= 320.dp) maxWidth * 0.475f else maxWidth * 0.76f
            // a video banner is 314 of 402, so the next one peeks in the same way
            val videoCardWidth = minOf(maxWidth * 0.78f, 340.dp)
            val videoRowCard: @Composable (HomeVideo) -> Unit = { video -> videoCard(video, videoCardWidth) }
            val hopInColumns = if (maxWidth >= 600.dp) 3 else 2

            val hopInCard: @Composable (LocalItem, Modifier) -> Unit = { localItem, cardModifier ->
                val (onClick, onLongClick) = when (localItem) {
                    is Song -> Pair<() -> Unit, () -> Unit>({ playSong(localItem) }, { showSongMenu(localItem) })
                    is Album -> Pair<() -> Unit, () -> Unit>(
                        { navController.navigate("album/${localItem.id}") },
                        {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            menuState.show {
                                AlbumMenu(originalAlbum = localItem, navController = navController, onDismiss = menuState::dismiss)
                            }
                        }
                    )
                    is Artist -> Pair<() -> Unit, () -> Unit>(
                        { navController.navigate("artist/${localItem.id}") },
                        {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            menuState.show {
                                ArtistMenu(originalArtist = localItem, coroutineScope = scope, onDismiss = menuState::dismiss)
                            }
                        }
                    )
                    is Playlist -> Pair<() -> Unit, () -> Unit>(
                        { openLocalPlaylist(localItem.id) },
                        { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
                    )
                }
                val playlist = localItem as? Playlist
                HomeHopInCard(
                    title = localItem.title,
                    subtitle = when (localItem) {
                        is Song -> localItem.artists.joinToString(", ") { it.name }
                        is Album -> localItem.artists.joinToString(", ") { it.name }
                        is Playlist -> pluralStringResource(R.plurals.n_song, localItem.songCount, localItem.songCount)
                        is Artist -> null
                    },
                    thumbnailUrl = playlist?.thumbnails?.firstOrNull() ?: localItem.thumbnailUrl,
                    isActive = when (localItem) {
                        is Song -> localItem.id == mediaMetadataState.value?.id
                        is Album -> localItem.id == mediaMetadataState.value?.album?.id
                        else -> false
                    },
                    isPlaying = isPlayingNow,
                    onClick = onClick,
                    onLongClick = onLongClick,
                    sharedElementKey = when (localItem) {
                        is Album -> "album-${localItem.id}"
                        is Playlist -> "playlist-${localItem.id}"
                        else -> null
                    },
                    cover = when {
                        playlist == null -> null
                        playlist.id == "liked" -> { size, shape ->
                            LikedSongsThumbnail(size = size, shape = shape)
                        }
                        else -> { size, shape ->
                            PlaylistThumbnail(
                                thumbnails = playlist.thumbnails,
                                size = size,
                                shape = shape,
                                placeHolder = {
                                    Icon(
                                        painter = painterResource(R.drawable.queue_music),
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.6f),
                                        modifier = Modifier.size(size / 3)
                                    )
                                },
                            )
                        }
                    },
                    modifier = cardModifier,
                )
            }

            val homeGlassState = remember { GlassState() }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .colorInspectTarget(ColorToken.PAGE)
            ) {
                val backgroundColor = com.mochyy.mochymusic.ui.theme.AppPalette.page
                CompositionLocalProvider(
                    com.mochyy.mochymusic.ui.component.LocalGridItemPadding provides 0.dp
                ) {
                    LazyColumn(
                        modifier = Modifier.glassRoot(
                            homeGlassState,
                            isActive = { heroGlassActive.value }
                        ),
                        state = lazylistState,
                        contentPadding = PaddingValues(
                            bottom = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
                        )
                    ) {
                when (homeStyle) {
                    HomeStyle.MOCHYY -> {
                        if (appearance.homeHeroStyle == "NONE") {
                            item(key = "hero_none", contentType = "spacer") {
                                Spacer(Modifier.height(WindowInsets.stableSystemBars.asPaddingValues().calculateTopPadding() + 56.dp))
                            }
                        } else {
                            item(key = "hero", contentType = "hero") {
                                HeroCarousel(
                                    keepListening = keepListening,
                                    lastPlayedSong = mediaMetadataState.value ?: lastPlayedSong,
                                    dailyDiscover = dailyDiscover,
                                    playerConnection = playerConnection,
                                    navController = navController,
                                    heroScrollProgressProvider = heroScrollProgressProvider,
                                    isLoading = isFirstLoad || starterSongs == null,
                                    hold = launchHold,
                                    gachaPool = gachaPool,
                                    starterItems = starterItems,
                                    playlistPicks = playlistPicks,
                                    similarRecommendations = similarRecommendations,
                                    onRepeat = mostPlayedSongsForHome,
                                    forgottenFavorites = forgottenFavorites,
                                    speedDialCovers = speedDialCovers,
                                    onSummonSpeedDial = openSpeedDial,
                                    rewrap = rewrapCard,
                                    onOpenRewrap = { menuState.showRewarpStory() },
                                    onShareRewrap = { card -> menuState.showRewrapCard(card.bundle) },
                                    modifier = Modifier.launchRise(order = 1),
                                )
                            }
                        }
                    }
                    HomeStyle.LISTEN_NOW -> {
                        item(key = "hero_listen_now", contentType = "hero_compact") {
                            // no glow under the launch bones; it fades in with the songs
                            val glowCoverUrls = remember(startListeningSongs, launchHold) {
                                if (launchHold) emptyList() else startListeningSongs.mapNotNull { it.thumbnailUrl }.take(2)
                            }
                            // a service's own endless radio heads the page, in the same item so the list never
                            // keeps its place below it when it shows up
                            val showWaveHero = waveOnTop && appearance.homeHeroStyle != "NONE"
                            Column {
                                if (showWaveHero) com.mochyy.mochymusic.ui.screens.wave.WaveCard(
                                    topSpace = WindowInsets.stableSystemBars.asPaddingValues().calculateTopPadding() + 56.dp,
                                )
                                HomeCompactTop(glowCoverUrls, topGlowVisibility, belowWave = showWaveHero) {
                                    if (launchHold) {
                                        BonesHost {
                                            HomeCompactTopBones(isHopIn = false)
                                        }
                                    } else if (startListeningSongs.isNotEmpty()) {
                                        HomeSectionTitle(title = stringResource(R.string.home_start_listening))
                                        HomeTrackGrid(
                                            items = startListeningSongs,
                                            state = startListeningGridState,
                                            rowSpacing = 6.dp,
                                            columnWidth = trackColumnWidth,
                                            key = { _, song -> "listen_now_${song.id}" },
                                            content = trackRow,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    HomeStyle.HOP_IN -> {
                        item(key = "hero_hop_in", contentType = "hero_compact") {
                            val topSpace = WindowInsets.stableSystemBars.asPaddingValues().calculateTopPadding() + 56.dp
                            if (waveOnTop && appearance.homeHeroStyle != "NONE") {
                                com.mochyy.mochymusic.ui.screens.wave.WaveCard(topSpace = topSpace)
                            } else {
                                Spacer(Modifier.height(topSpace + 16.dp))
                            }
                        }
                    }
                }

                // Dynamic order & visibility driven by GeneAppearance Home settings
                fun emitHomeSection(section: HomeSection) {
                    when (section) {
                        HomeSection.Pinned -> {
                            pinnedItems.takeIf { it.isNotEmpty() }?.let { items ->
                                homeItem("pinned_title", revealSeen, "title") {
                                    HomeSectionTitle(title = stringResource(R.string.library_pinned))
                                }
                                homeItem("pinned_list", revealSeen, "cardRow") {
                                    HomeCardRow("pinned", items, revealSeen, key = { it.id }, content = ytItemCard)
                                }
                            }
                        }
                        HomeSection.RecentlyPlayed -> {
                            recentlyPlayed?.takeIf { it.isNotEmpty() }?.let { items ->
                                homeItem("recently_played_title", revealSeen, "title") {
                                    HomeSectionTitle(
                                        title = stringResource(R.string.recently_played),
                                        onClick = { navController.navigate("section_detail/recently_played") }
                                    )
                                }
                                homeItem("recently_played_list", revealSeen, "cardRow") {
                                    HomeCardRow("recently_played", items, revealSeen, key = { it.id }, content = localItemCard)
                                }
                            }
                        }
                        HomeSection.MostPlayed -> {
                            mostPlayedSongsForHome?.takeIf { it.isNotEmpty() }?.let { mostPlayed ->
                                homeItem("most_played_title", revealSeen, "title") {
                                    HomeSectionTitle(
                                        title = stringResource(R.string.home_most_played),
                                        onClick = { navController.navigate("section_detail/most_played") },
                                    )
                                }
                                homeItem("most_played_list", revealSeen, "trackGrid") {
                                    HomeTrackGrid(
                                        items = mostPlayed,
                                        state = quickPicksLazyGridState,
                                        rowSpacing = 6.dp,
                                        columnWidth = trackColumnWidth,
                                        key = { _, song -> song.id },
                                        content = rankedTrackRow,
                                    )
                                }
                            }
                        }
                        HomeSection.History -> {
                            recentHistorySongs?.takeIf { it.isNotEmpty() }?.let { history ->
                                homeItem("history_title", revealSeen, "title") {
                                    HomeSectionTitle(
                                        title = stringResource(R.string.home_history),
                                        onClick = { navController.navigate("history") }
                                    )
                                }
                                homeItem("history_list", revealSeen, "trackGrid") {
                                    HomeTrackGrid(
                                        items = history,
                                        state = rememberTrackGridState(),
                                        rowSpacing = 6.dp,
                                        columnWidth = trackColumnWidth,
                                        key = { index, song -> "history_${index}_${song.id}" },
                                        content = trackRow,
                                    )
                                }
                            }
                        }
                        HomeSection.FromTheCommunity -> {
                            communityPlaylists?.takeIf { it.isNotEmpty() }?.let { playlists ->
                                homeItem("community_playlists_title", revealSeen, "title") {
                                    HomeSectionTitle(
                                        title = stringResource(R.string.from_the_community),
                                        onClick = { navController.navigate("section_detail/from_the_community") }
                                    )
                                }
                                homeItem("community_playlists_content", revealSeen, "cardRow") {
                                    HomeCardRow("community_playlists", playlists, revealSeen, key = { it.playlist.id }, content = communityCard)
                                }
                            }
                        }
                        HomeSection.ArtistList -> {
                            artistListItems?.takeIf { it.isNotEmpty() }?.let { items ->
                                homeItem("artist_list_title", revealSeen, "title") {
                                    // just a title: each box below is its own artist's page
                                    HomeSectionTitle(title = stringResource(R.string.artist_list))
                                }
                                homeItem("artist_list_content", revealSeen, "cardRow") {
                                    HomeCardRow("artist_list", items, revealSeen, key = { "${it.artistId}_${it.artistName}" }, content = artistGroupCard)
                                }
                            }
                        }
                        HomeSection.AllTimeHits -> {
                            allTimeHits?.takeIf { it.isNotEmpty() }?.let { hits ->
                                homeItem("all_time_hits_title", revealSeen, "title") {
                                    HomeSectionTitle(
                                        title = stringResource(R.string.all_time_hits),
                                        onClick = { navController.navigate("section_detail/all_time_hits") }
                                    )
                                }
                                homeItem("all_time_hits_list", revealSeen, "cardRow") {
                                    HomeCardRow("all_time_hits", hits, revealSeen, key = { it.id }, content = hitsCard)
                                }
                            }
                        }
                        HomeSection.LiveShows, HomeSection.MusicVideos -> {
                            val isLive = section == HomeSection.LiveShows
                            (if (isLive) liveRow else musicVideoRow)?.takeIf { it.isNotEmpty() }?.let { videos ->
                                homeItem("${section.id}_title", revealSeen, "title") {
                                    HomeSectionTitle(
                                        title = stringResource(if (isLive) R.string.live_shows else R.string.music_videos_for_you),
                                        onClick = { navController.navigate("section_detail/${section.id}") }
                                    )
                                }
                                homeItem("${section.id}_list", revealSeen, "cardRow") {
                                    HomeCardRow(section.id, videos, revealSeen, key = { it.item.id }, content = videoRowCard)
                                }
                            }
                        }
                        is HomeSection.Category -> {
                            homeCategories?.firstOrNull { it.id == section.categoryId }?.let { category ->
                                homeItem("${section.id}_title", revealSeen, "title") {
                                    val title = when (category.kind) {
                                        HomeCategory.Kind.NewFromArtists -> stringResource(R.string.home_new_from_your_artists)
                                        else -> category.title
                                    }
                                    HomeSectionTitle(
                                        label = category.label ?: when (category.kind) {
                                            HomeCategory.Kind.BecauseYouLike -> stringResource(R.string.home_because_you_like)
                                            HomeCategory.Kind.MoreLikeArtist -> stringResource(R.string.home_more_like)
                                            HomeCategory.Kind.YourGenre -> stringResource(R.string.home_because_you_listen_to)
                                            HomeCategory.Kind.NewGenre -> stringResource(R.string.home_try_something_new)
                                            HomeCategory.Kind.NewFromArtists -> null
                                            HomeCategory.Kind.ServiceShelf -> stringResource(R.string.home_service_for_you)
                                        },
                                        title = title,
                                        thumbnail = category.thumbnailUrl?.let { thumbnailUrl ->
                                            {
                                                AsyncImage(
                                                    model = thumbnailUrl.resize(90, 90),
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.lookCover()
                                                        .size(30.dp)
                                                        .clip(
                                                            if (category.kind == HomeCategory.Kind.MoreLikeArtist) {
                                                                CircleShape
                                                            } else {
                                                                RoundedCornerShape(ThumbnailCornerRadius)
                                                            }
                                                        )
                                                )
                                            }
                                        },
                                        onClick = category.endpoint?.let { endpoint ->
                                            {
                                                if (category.kind == HomeCategory.Kind.MoreLikeArtist) {
                                                    navController.navigate("artist/${endpoint.browseId}")
                                                } else {
                                                    navController.navigate("genre/${endpoint.browseId}?params=${endpoint.params}")
                                                }
                                            }
                                        },
                                    )
                                }
                                homeItem("${section.id}_list", revealSeen, "cardRow") {
                                    HomeCardRow(section.id, category.items, revealSeen, key = { it.id }, content = ytItemCard)
                                }
                            }
                        }
                        HomeSection.AccountPlaylists -> {
                            if (!localPlaylists.isNullOrEmpty() || !accountPlaylists.isNullOrEmpty()) {
                                homeItem("account_playlists_title", revealSeen, "title") {
                                    Box {
                                        HomeSectionTitle(
                                            label = stringResource(R.string.home_your_playlists),
                                            title = accountName,
                                            thumbnail = {
                                                if (profileImageUrl != null) {
                                                    AsyncImage(
                                                        model = profileImageRequest,
                                                        placeholder = painterResource(id = R.drawable.person),
                                                        error = painterResource(id = R.drawable.person),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.lookCover()
                                                            .size(30.dp)
                                                            .clip(CircleShape)
                                                    )
                                                } else {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.person),
                                                        contentDescription = null,
                                                        tint = Color.White.copy(alpha = 0.69f),
                                                        modifier = Modifier.size(30.dp)
                                                    )
                                                }
                                            },
                                        )

                                    }
                                }

                                homeItem("account_playlists_list", revealSeen, "cardRow") {
                                    LazyRow(
                                        state = rememberCardRowState(),
                                        contentPadding = PaddingValues(horizontal = HomeContentInset),
                                        horizontalArrangement = Arrangement.spacedBy(HomeCardSpacing)
                                    ) {
                                        localPlaylists?.let { items ->
                                            items(items = items, key = { it.id }) { item ->
                                                localItemCard(item)
                                            }
                                        }
                                        accountPlaylists?.let { items ->
                                            items(items = items, key = { it.id }) { item ->
                                                ytItemCard(item)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        HomeSection.DontForgetTheseSongs -> {
                            forgottenFavorites?.takeIf { it.isNotEmpty() }?.let { forgottenFavorites ->
                                homeItem("forgotten_favorites_title", revealSeen, "title") {
                                    HomeSectionTitle(
                                        title = stringResource(R.string.dont_forget_these_songs),
                                        onClick = { navController.navigate("section_detail/forgotten_favorites") },
                                    )
                                }
                                homeItem("forgotten_favorites_list", revealSeen, "trackGrid") {
                                    HomeTrackGrid(
                                        items = forgottenFavorites,
                                        state = forgottenFavoritesLazyGridState,
                                        rowSpacing = 6.dp,
                                        columnWidth = trackColumnWidth,
                                        key = { _, song -> song.id },
                                        content = trackRow,
                                    )
                                }
                            }
                        }
                        HomeSection.RecommendedForYou -> {
                            val recs = userRecommendedSongs
                            if (recs.isNotEmpty()) {
                                val owner = speedDialOwner
                                homeItem("recommended_for_you_title", revealSeen, "title") {
                                    HomeSectionTitle(
                                        title = if (owner != null) {
                                            stringResource(R.string.home_recommended_for_user, owner)
                                        } else {
                                            stringResource(R.string.home_recommended_for_you)
                                        },
                                        label = stringResource(R.string.home_recommended_eyebrow),
                                    )
                                }
                                homeItem("recommended_for_you_list", revealSeen, "trackGrid") {
                                    HomeTrackGrid(
                                        items = recs,
                                        state = recommendedForYouGridState,
                                        rowSpacing = 6.dp,
                                        columnWidth = trackColumnWidth,
                                        key = { _, song -> song.id },
                                    ) { _, song ->
                                        HomeTrackRow(
                                            thumbnailUrl = song.thumbnail,
                                            songId = song.id,
                                            title = song.title,
                                            subtitle = song.artists.joinToString(", ") { it.name },
                                            isActive = song.id == mediaMetadataState.value?.id,
                                            isPlaying = isPlayingNow,
                                            onClick = {
                                                playerConnection.playQueue(
                                                    YouTubeQueue.forSong(song.endpoint, song.toMediaMetadata())
                                                )
                                            },
                                            onLongClick = { showYtItemMenu(song) },
                                            onMoreClick = { showYtItemMenu(song) },
                                        )
                                    }
                                }
                            }
                        }
                        is HomeSection.HomePageSection -> {
                            val sectionData = homePage?.sections?.getOrNull(section.index)
                            sectionData?.let {
                                homeItem("home_section_title_${section.id}", revealSeen, "title") {
                                    HomeSectionTitle(
                                        title = sectionData.title,
                                        label = sectionData.label,
                                        thumbnail = sectionData.thumbnail?.let { thumbnailUrl ->
                                            {
                                                val shape = if (sectionData.endpoint?.isArtistEndpoint == true) {
                                                    CircleShape
                                                } else {
                                                    RoundedCornerShape(ThumbnailCornerRadius)
                                                }
                                                AsyncImage(
                                                    model = thumbnailUrl,
                                                    contentDescription = null,
                                                    modifier = Modifier.lookCover()
                                                        .size(30.dp)
                                                        .clip(shape)
                                                )
                                            }
                                        },
                                        onClick = sectionData.endpoint?.let { endpoint ->
                                            {
                                                val browseId = endpoint.browseId?.takeIf { it.isNotBlank() }
                                                if (browseId != null) {
                                                    when {
                                                        browseId == "FEmusic_moods_and_genres" ->
                                                            navController.navigate("mood_and_genres")
                                                        endpoint.params != null ->
                                                            navController.navigate(
                                                                "youtube_browse/${android.net.Uri.encode(browseId)}?params=${android.net.Uri.encode(endpoint.params)}"
                                                            )
                                                        else ->
                                                            navController.navigate("browse/${android.net.Uri.encode(browseId)}")
                                                    }
                                                }
                                            }
                                        },
                                    )
                                }

                                homeItem("home_section_list_${section.id}", revealSeen, "cardRow") {
                                    val videos = feedVideoRows[section.index]
                                    if (videos != null) {
                                        HomeCardRow(
                                            "home_section_${section.id}",
                                            videos,
                                            revealSeen,
                                            key = { it.item.id },
                                            content = videoRowCard,
                                        )
                                    } else {
                                        HomeCardRow("home_section_${section.id}", sectionData.items, revealSeen, key = { it.id }, content = ytItemCard)
                                    }
                                }
                            }
                        }
                    }
                }

                if (!launchHold) {
                    val categories = homeCategories.orEmpty()
                    val releaseCats = categories.filter { it.kind == HomeCategory.Kind.NewFromArtists }
                    val artistCats = categories.filter { it.kind == HomeCategory.Kind.MoreLikeArtist }
                    val mixCats = categories.filter {
                        it.kind != HomeCategory.Kind.NewFromArtists && it.kind != HomeCategory.Kind.MoreLikeArtist
                    }
                    val feedSections = homePage?.sections.orEmpty()
                        .mapIndexed { index, section -> index to section }
                        .filter { (index, section) ->
                            feedVideoKinds[index] != FeedVideoKind.Live && feedVideoKinds[index] != FeedVideoKind.MusicVideos &&
                                !(section.isSpeedDial && homeStyle == HomeStyle.MOCHYY)
                        }
                    val releaseFeed = feedSections.filter { (_, sec) ->
                        sec.title.contains("релиз", ignoreCase = true) ||
                            sec.title.contains("новин", ignoreCase = true) ||
                            sec.title.contains("release", ignoreCase = true) ||
                            sec.title.contains("new ", ignoreCase = true)
                    }
                    val releaseIndices = releaseFeed.map { it.first }.toSet()
                    val podcastFeed = feedSections.filter { (idx, sec) ->
                        idx !in releaseIndices && (
                            sec.title.contains("подкаст", ignoreCase = true) ||
                                sec.title.contains("podcast", ignoreCase = true) ||
                                sec.title.contains("шоу", ignoreCase = true) ||
                                sec.title.contains("эпизод", ignoreCase = true)
                        )
                    }
                    val podcastIndices = podcastFeed.map { it.first }.toSet()
                    val otherFeed = feedSections.filter { (idx, _) -> idx !in releaseIndices && idx !in podcastIndices }

                    val fullSlotOrder = com.mochyy.mochymusic.ui.appearance.normalizedHomeSectionsOrder(appearance.homeSectionsOrder)

                    visibleHomeSlots.forEach { slotId ->
                        val slotLabel = com.mochyy.mochymusic.ui.appearance.HomeSectionDef.byId(slotId)?.label ?: slotId
                        val canMoveUp = fullSlotOrder.indexOf(slotId) > 0
                        val canMoveDown = fullSlotOrder.indexOf(slotId) in 0 until fullSlotOrder.lastIndex

                        var slotEmitted = false
                        if (isEditingHomeSections) {
                            item(key = "home_edit_bar_$slotId", contentType = "home_edit_bar") {
                                HomeEditableSectionBar(
                                    title = slotLabel,
                                    canMoveUp = canMoveUp,
                                    canMoveDown = canMoveDown,
                                    onMoveUp = { mutateHomeSlotOrder(slotId, -1) },
                                    onMoveDown = { mutateHomeSlotOrder(slotId, 1) },
                                    onHide = { hideHomeSlotFromPreview(slotId) },
                                )
                            }
                        }

                        when (slotId) {
                            "quick" -> {
                                if (pinnedItems.isNotEmpty()) {
                                    emitHomeSection(HomeSection.Pinned)
                                    slotEmitted = true
                                }
                                if (recentlyPlayed?.isNotEmpty() == true) {
                                    emitHomeSection(HomeSection.RecentlyPlayed)
                                    slotEmitted = true
                                }
                            }
                            "sotd" -> {
                                val sotdSong = mostPlayedSongsForHome?.firstOrNull() ?: recentHistorySongs?.firstOrNull()
                                val sotdDiscover = (dailyDiscover?.firstOrNull()?.recommendation as? SongItem)
                                if (sotdSong != null || sotdDiscover != null) {
                                    slotEmitted = true
                                    homeItem("sotd_card", revealSeen, "sotd") {
                                        HomeSongOfDayCard(
                                            title = sotdDiscover?.title ?: sotdSong?.song?.title.orEmpty(),
                                            artist = sotdDiscover?.artists?.joinToString { it.name }
                                                ?: sotdSong?.artists?.joinToString { it.name }.orEmpty(),
                                            thumbnailUrl = sotdDiscover?.thumbnail ?: sotdSong?.song?.thumbnailUrl,
                                            onClick = {
                                                when {
                                                    sotdSong != null -> playSong(sotdSong)
                                                    sotdDiscover != null -> playerConnection.playQueue(
                                                        YouTubeQueue.forSong(sotdDiscover.endpoint, sotdDiscover.toMediaMetadata())
                                                    )
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                            "time" -> {
                                val tracks = recentHistorySongs.orEmpty().ifEmpty { mostPlayedSongsForHome.orEmpty() }
                                val totalSecs = tracks.sumOf { it.song.duration.coerceAtLeast(0) }
                                if (tracks.isNotEmpty() || isEditingHomeSections) {
                                    slotEmitted = true
                                    homeItem("listening_time_card", revealSeen, "time") {
                                        HomeListeningTimeCard(
                                            trackCount = tracks.size,
                                            totalSeconds = totalSecs,
                                            onClick = { navController.navigate("history") },
                                        )
                                    }
                                }
                            }
                            "mixes" -> {
                                mixCats.forEach { cat ->
                                    emitHomeSection(HomeSection.Category(cat.id))
                                    slotEmitted = true
                                }
                                if (forgottenFavorites?.isNotEmpty() == true) {
                                    emitHomeSection(HomeSection.DontForgetTheseSongs)
                                    slotEmitted = true
                                }
                            }
                            "now" -> {
                                if (showWave && homeStyle == HomeStyle.MOCHYY && appearance.homeHeroStyle != "NONE") {
                                    item(key = "wave", contentType = "wave") {
                                        com.mochyy.mochymusic.ui.screens.wave.WaveCard()
                                    }
                                    slotEmitted = true
                                }
                                if (liveRow?.isNotEmpty() == true) {
                                    emitHomeSection(HomeSection.LiveShows)
                                    slotEmitted = true
                                }
                                if (musicVideoRow?.isNotEmpty() == true) {
                                    emitHomeSection(HomeSection.MusicVideos)
                                    slotEmitted = true
                                }
                            }
                            "chart" -> {
                                if (showTopCharts) {
                                    item(key = "top_charts", contentType = "top_charts") {
                                        com.mochyy.mochymusic.ui.screens.wave.TopChartsSection(viewModel = waveViewModel)
                                    }
                                    slotEmitted = true
                                }
                                if (allTimeHits?.isNotEmpty() == true) {
                                    emitHomeSection(HomeSection.AllTimeHits)
                                    slotEmitted = true
                                }
                            }
                            "history" -> {
                                if (recentHistorySongs?.isNotEmpty() == true) {
                                    emitHomeSection(HomeSection.History)
                                    slotEmitted = true
                                }
                            }
                            "releases" -> {
                                releaseCats.forEach { cat ->
                                    emitHomeSection(HomeSection.Category(cat.id))
                                    slotEmitted = true
                                }
                                releaseFeed.forEach { (idx, sec) ->
                                    emitHomeSection(HomeSection.HomePageSection(idx, sec.title))
                                    slotEmitted = true
                                }
                            }
                            "artists" -> {
                                if (artistListItems?.isNotEmpty() == true) {
                                    emitHomeSection(HomeSection.ArtistList)
                                    slotEmitted = true
                                }
                                artistCats.forEach { cat ->
                                    emitHomeSection(HomeSection.Category(cat.id))
                                    slotEmitted = true
                                }
                            }
                            "user_playlists" -> {
                                if (communityPlaylists?.isNotEmpty() == true) {
                                    emitHomeSection(HomeSection.FromTheCommunity)
                                    slotEmitted = true
                                }
                                if (accountPlaylists?.isNotEmpty() == true || localPlaylists?.isNotEmpty() == true) {
                                    emitHomeSection(HomeSection.AccountPlaylists)
                                    slotEmitted = true
                                }
                            }
                            "podcasts" -> {
                                podcastFeed.forEach { (idx, sec) ->
                                    emitHomeSection(HomeSection.HomePageSection(idx, sec.title))
                                    slotEmitted = true
                                }
                            }
                            "top_listeners" -> {
                                if (mostPlayedSongsForHome?.isNotEmpty() == true) {
                                    emitHomeSection(HomeSection.MostPlayed)
                                    slotEmitted = true
                                }
                                otherFeed.forEach { (idx, sec) ->
                                    emitHomeSection(HomeSection.HomePageSection(idx, sec.title))
                                    slotEmitted = true
                                }
                            }
                        }

                        if (!slotEmitted && isEditingHomeSections) {
                            item(key = "home_edit_empty_$slotId", contentType = "home_edit_placeholder") {
                                HomeEditingSlotPlaceholder(title = slotLabel)
                            }
                            slotEmitted = true
                        }
                        if (slotEmitted) {
                            item(key = "section_spacer_$slotId", contentType = "spacer") {
                                Spacer(modifier = Modifier.height(if (isEditingHomeSections) 18.dp else 30.dp))
                            }
                        }
                    }
                }

                item(key = "bottom_spacer", contentType = "spacer") {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
            }

            if (!com.mochyy.mochymusic.ui.theme.LookTheme.hideTopBar) {
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {

                com.mochyy.mochymusic.ui.utils.OwnScope {
                val showHeroOverlay by remember { derivedStateOf { heroScrollProgressProvider() > 0.01f } }
                if (showHeroOverlay) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer {
                                val p = heroScrollProgressProvider().coerceIn(0f, 1f)
                                val sp = (playerBottomSheetState?.progress ?: 0f).coerceIn(0f, 1f)
                                // fade by alpha as the player rises instead of mutating maxBlurRadius and rebuilding the blur shader every frame
                                alpha = p * (1f - sp * 1.5f).coerceIn(0f, 1f)
                            }
                    ) {
                        ProgressiveGlassBackground(
                            state = homeGlassState,
                            maxBlurRadius = { 50f },
                            foundationColor = backgroundColor,
                            direction = BlurDirection.BottomToTop,

                            steps = 3,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    val progressiveBar = com.mochyy.mochymusic.ui.component.rememberProgressiveBlur()
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .drawWithCache {
                                // every stop is black, so the fade is built once and only its alpha follows the scroll
                                val fade = if (progressiveBar) {
                                    Brush.verticalGradient(
                                        0f to com.mochyy.mochymusic.ui.theme.AppPalette.page.copy(alpha = 0.9f),
                                        0.3f to com.mochyy.mochymusic.ui.theme.AppPalette.page.copy(alpha = 0.6f),
                                        0.6f to com.mochyy.mochymusic.ui.theme.AppPalette.page.copy(alpha = 0.3f),
                                        1f to Color.Transparent
                                    )
                                } else {
                                    androidx.compose.ui.graphics.SolidColor(com.mochyy.mochymusic.ui.theme.AppPalette.page.copy(alpha = com.mochyy.mochymusic.ui.component.FlatBarScrimAlpha))
                                }
                                onDrawBehind {
                                    drawRect(brush = fade, alpha = heroScrollProgressProvider().coerceIn(0f, 1f))
                                }
                            }
                    )
                }
                }

                com.mochyy.mochymusic.ui.utils.OwnScope {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = WindowInsets.stableSystemBars.asPaddingValues().calculateTopPadding() + 14.dp,
                            bottom = 16.dp,
                            start = HomeContentInset,
                            end = 30.dp
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isScrolled by remember { derivedStateOf { heroScrollProgress > 0.5f } }
                    val topBarProgressState = animateFloatAsState(
                        targetValue = if (isScrolled) 1f else 0f,
                        animationSpec = com.mochyy.mochymusic.ui.utils.MochyMotion.Header,
                        label = "topBarProgress"
                    )

                    // the brand mark over the hero, swapped for a bold home once the hero scrolls away, and it's where the launch intro lands the splash mark
                    Box(contentAlignment = Alignment.CenterStart) {
                        Icon(
                            painter = com.mochyy.mochymusic.ui.component.geneMarkPainter(),
                            contentDescription = "Gene",
                            tint = androidx.compose.ui.graphics.Color.Unspecified,
                            modifier = Modifier
                                .launchMarkTarget()
                                .size(HomeMarkWidth, HomeMarkHeight)
                                .graphicsLayer {
                                    val p = topBarProgressState.value
                                    val a = 1f - p
                                    alpha = a
                                    val scale = 1f - p * 0.25f
                                    scaleX = scale
                                    scaleY = scale
                                    transformOrigin = TransformOrigin(0f, 0.5f)
                                    // drop the blur once hidden and step by 3 px so the fade reuses ~5 tiny targets
                                    val blurPx = ((p * 15f) / 3f).toInt() * 3f
                                    renderEffect = if (a > 0.001f && blurPx > 0.5f) BlurEffectCache.element(blurPx) else null
                                }
                        )

                        Text(
                            text = stringResource(R.string.home),
                            style = TextStyle(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp,
                                letterSpacing = (-0.06).em,
                            ),
                            color = com.mochyy.mochymusic.ui.theme.AppPalette.ink,
                            maxLines = 1,
                            modifier = Modifier.graphicsLayer {
                                val p = topBarProgressState.value
                                alpha = p
                                // drop the blur while at alpha 0 and step by 3 px so the title fade reuses ~5 tiny targets
                                val blurPx = (((1f - p) * 15f) / 3f).toInt() * 3f
                                renderEffect = if (p > 0.001f && blurPx > 0.5f) BlurEffectCache.element(blurPx) else null
                            }
                        )
                    }

                    val (profileAnchorMod, openProfilePopup) = rememberProfilePopupAnchor(
                        anchorId = "home",
                        navController = navController,
                        popupSheets = menuState,
                        showEditHome = true,
                    )
                    Box(
                        modifier = Modifier
                            .launchRise(order = 0, distance = HomeTopBarRise)
                            .graphicsLayer {
                                val scale = 1f - (topBarProgressState.value * 0.1f)
                                scaleX = scale
                                scaleY = scale
                                transformOrigin = TransformOrigin(1f, 0.5f)
                            }
                            .height(44.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = openProfilePopup),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            val avatarBoundsModifier = profileAnchorMod
                            if (profileImageUrl != null) {
                                AsyncImage(
                                    model = profileImageRequest,
                                    placeholder = painterResource(R.drawable.person),
                                    error = painterResource(R.drawable.person),
                                    contentDescription = stringResource(R.string.profile_label),
                                    modifier = avatarBoundsModifier
                                        .size(36.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = avatarBoundsModifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.person),
                                        contentDescription = stringResource(R.string.profile_label),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
            }
        }


        }
    }
    }
}

@Composable
private fun HomeEditableSectionBar(
    title: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onHide: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF1A1A1E).copy(alpha = 0.92f))
            .border(0.75.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.drag_handle),
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.65f),
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = title,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (canMoveUp) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .clickable(onClick = onMoveUp),
            ) {
                Icon(painterResource(R.drawable.arrow_upward), contentDescription = "Вверх", tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
        if (canMoveDown) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .clickable(onClick = onMoveDown),
            ) {
                Icon(painterResource(R.drawable.arrow_downward), contentDescription = "Вниз", tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
                .clickable(onClick = onHide),
        ) {
            Icon(painterResource(R.drawable.visibility_off), contentDescription = "Скрыть", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun HomeEditingSlotPlaceholder(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(0.75.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(
            text = "$title • пока пусто",
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun HomeSongOfDayCard(
    title: String,
    artist: String,
    thumbnailUrl: String?,
    onClick: () -> Unit,
) {
    val accent = com.mochyy.mochymusic.ui.appearance.AppearanceStore.resolvedAccent(
        com.mochyy.mochymusic.ui.appearance.LocalGeneAppearance.current,
        dark = com.mochyy.mochymusic.ui.theme.AppPalette.dark,
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(com.mochyy.mochymusic.ui.theme.AppPalette.ink.copy(alpha = 0.07f))
            .clickable(onClick = onClick)
            .padding(12.dp),
    ) {
        AsyncImage(
            model = thumbnailUrl?.resize(240, 240),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(com.mochyy.mochymusic.ui.theme.AppPalette.ink.copy(alpha = 0.1f)),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "ПЕСНЯ ДНЯ",
                color = accent,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
            )
            Text(
                text = title,
                color = com.mochyy.mochymusic.ui.theme.AppPalette.ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (artist.isNotBlank()) {
                Text(
                    text = artist,
                    color = com.mochyy.mochymusic.ui.theme.AppPalette.ink.copy(alpha = 0.62f),
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(accent),
        ) {
            Icon(painterResource(R.drawable.play), contentDescription = "Слушать", tint = Color.Black, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun HomeListeningTimeCard(
    trackCount: Int,
    totalSeconds: Int,
    onClick: () -> Unit,
) {
    val hours = totalSeconds / 3600
    val mins = (totalSeconds % 3600) / 60
    val formatted = if (hours > 0) "${hours} ч ${mins} мин" else "${mins} мин"
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(com.mochyy.mochymusic.ui.theme.AppPalette.ink.copy(alpha = 0.07f))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Время в музыке",
                color = com.mochyy.mochymusic.ui.theme.AppPalette.ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = if (trackCount > 0) "$formatted • $trackCount недавних треков" else "Статистика появится после прослушиваний",
                color = com.mochyy.mochymusic.ui.theme.AppPalette.ink.copy(alpha = 0.62f),
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            painter = painterResource(R.drawable.history),
            contentDescription = null,
            tint = com.mochyy.mochymusic.ui.theme.AppPalette.ink.copy(alpha = 0.72f),
            modifier = Modifier.size(20.dp),
        )
    }
}
