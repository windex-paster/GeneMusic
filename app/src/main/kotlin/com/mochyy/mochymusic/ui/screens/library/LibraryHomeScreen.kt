// the library tab's landing page, a collapsing title and search then the all, local, cached, history, genres and imported tabs, all has the import banner, pinned, the four category cards, recently added and liked, and a progress card sits at the top of all and local whlie songs download or files come in

package com.mochyy.mochymusic.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.ui.appearance.AppearanceEditorController
import com.mochyy.mochymusic.ui.appearance.AppearanceStore
import com.mochyy.mochymusic.ui.appearance.LocalGeneAppearance
import com.mochyy.mochymusic.ui.menu.PlaylistMenu
import com.mochyy.mochymusic.ui.menu.AlbumMenu
import com.mochyy.mochymusic.ui.menu.ArtistMenu
import com.mochyy.mochymusic.ui.menu.rememberResyncAll
import com.mochyy.mochymusic.ui.theme.CircleShape
import com.mochyy.mochymusic.ui.theme.RoundedCornerShape
import com.mochyy.mochymusic.ui.utils.resize
import com.mochyy.mochymusic.LocalPlayerAwareWindowInsets
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.constants.HideLibraryImportBannerKey
import com.mochyy.mochymusic.constants.ProfilePicUriKey
import com.mochyy.mochymusic.db.entities.Song
import com.mochyy.mochymusic.extensions.toMediaItem
import com.mochyy.mochymusic.models.TransferBatch
import com.mochyy.mochymusic.playback.queues.ListQueue
import com.mochyy.mochymusic.ui.component.GlassState
import com.mochyy.mochymusic.ui.component.LikedCover
import com.mochyy.mochymusic.ui.component.LocalMenuState
import com.mochyy.mochymusic.ui.component.navigateToTab
import com.mochyy.mochymusic.ui.menu.SongMenu
import com.mochyy.mochymusic.ui.screens.profiles.rememberProfilePopupAnchor
import com.mochyy.mochymusic.ui.screens.search.SearchAvatar
import com.mochyy.mochymusic.ui.screens.search.SearchHorizontalPadding
import com.mochyy.mochymusic.ui.screens.search.rememberCollapseProgress
import com.mochyy.mochymusic.ui.screens.settings.importsync.ImportProgressRoute
import com.mochyy.mochymusic.utils.rememberPreference
import com.mochyy.mochymusic.viewmodels.HistoryViewModel
import com.mochyy.mochymusic.viewmodels.LibraryHomeViewModel
import com.mochyy.mochymusic.viewmodels.LocalGenresViewModel
import com.mochyy.mochymusic.viewmodels.LibraryImportViewModel
import com.mochyy.mochymusic.module.catalog.SongItem
import com.mochyy.mochymusic.module.catalog.CatalogItem
import kotlin.math.ceil

// the biggest a pinned cover gets before another one fits in its row
private val PinnedTileMax = 150.dp
private val PinnedGap = 12.dp

@Composable
fun LibraryHomeScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    pureBlack: Boolean = false,
) {
    val viewModel: LibraryHomeViewModel = hiltViewModel()
    val importViewModel: LibraryImportViewModel = hiltViewModel()
    val playerConnection = LocalPlayerConnection.current
    val menuState = LocalMenuState.current

    val pinnedItems by viewModel.pinnedItems.collectAsState()
    val playlistsRaw by viewModel.playlists.collectAsState()
    val artistsRaw by viewModel.artists.collectAsState()
    val albumsRaw by viewModel.albums.collectAsState()
    val songs by viewModel.songs.collectAsState()
    val likedSongs by viewModel.likedSongs.collectAsState()
    val importedSources by viewModel.importedSources.collectAsState()
    val playlistSources by viewModel.playlistSources.collectAsState()
    val importedAlbums by viewModel.importedAlbums.collectAsState()
    val importProgress by viewModel.importProgress.collectAsState()
    val downloads by importViewModel.downloads.collectAsState()
    val localImports by importViewModel.localImports.collectAsState()

    val appearance = LocalGeneAppearance.current
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val artists = remember(artistsRaw, appearance.libSortArtists) { sortArtistsByOption(artistsRaw, appearance.libSortArtists) }
    val albums = remember(albumsRaw, appearance.libSortAlbums) { sortAlbumsByOption(albumsRaw, appearance.libSortAlbums) }
    val playlists = remember(playlistsRaw, appearance.libSortPlaylists) { sortPlaylistsByOption(playlistsRaw, appearance.libSortPlaylists) }

    var tab by rememberSaveable { mutableStateOf(libraryTabFromDefaultId(appearance.libDefaultTab)) }
    val visibleTabs = remember(appearance.libTabsOrder, appearance.libTabsHidden) { visibleLibraryTabs(appearance) }
    LaunchedEffect(appearance.libDefaultTab) {
        if (AppearanceEditorController.isOpen) {
            tab = libraryTabFromDefaultId(appearance.libDefaultTab)
        }
    }
    LaunchedEffect(visibleTabs) {
        if (tab !in visibleTabs) {
            tab = visibleTabs.firstOrNull() ?: LibraryTab.All
        }
    }
    // only the open tab's shelf is collected; null while it is first read
    val shelfData = tab.shelf?.let { collectShelfTabData(viewModel, it) }
    val localActions = rememberLocalImportActions(importViewModel)

    // read inside the Cached and History tabs' rows only, so playback changes don't recompose this screen
    val nowPlaying = playerConnection?.mediaMetadata?.collectAsState()
    val isPlaying = playerConnection?.isEffectivelyPlaying?.collectAsState()

    // the History and Genres tabs only load once they're opened: one reads every play, the other every local song's genre
    val historyEvents = if (tab == LibraryTab.History) {
        hiltViewModel<HistoryViewModel>().events.collectAsState().value
    } else {
        null
    }
    val genres = if (tab == LibraryTab.Genres) {
        hiltViewModel<LocalGenresViewModel>().genres.collectAsState().value
    } else {
        null
    }

    val profilePicStr by rememberPreference(ProfilePicUriKey, defaultValue = "")
    val (hideImportBanner, onHideImportBannerChange) = rememberPreference(HideLibraryImportBannerKey, defaultValue = false)

    var query by remember { mutableStateOf(TextFieldValue()) }
    // filtered off the main thread so typing in a large library never stalls the keyboard frame
    val results by produceState(
        initialValue = emptyList(),
        query.text,
        songs,
        artists,
        albums,
        playlists,
        tab,
        shelfData,
    ) {
        val q = query.text.trim()
        if (q.isBlank()) {
            value = emptyList()
            return@produceState
        }
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            if (tab.shelf != null) {
                shelfData?.let { searchShelf(q, it.songs, it.artists, it.albums, it.playlists) }.orEmpty()
            } else {
                searchLibrary(q, songs, artists, albums, playlists)
            }
        }
    }
    val services = remember(importedSources, playlists, playlistSources, importedAlbums) {
        importedServices(importedSources, playlists, playlistSources, importedAlbums)
    }

    val listState = rememberLazyListState()
    val glassState = remember { GlassState() }
    val collapse = rememberCollapseProgress(listState)
    val bottomInset = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()

    val openImportSheet = { menuState.showLibraryImportSheet() }
    val openImportProgress = { navController.navigate(ImportProgressRoute) }
    val resyncAll = rememberResyncAll(navController)
    val openTransfer = { kind: TransferKind -> menuState.showTransferSheet(kind, importViewModel) }
    val activeTabTitle = stringResource(tab.labelRes)
    val sortedLocalShelf = remember(shelfData, tab, appearance.libSortLocal) {
        shelfData?.takeIf { tab == LibraryTab.Local }?.let { raw ->
            ShelfTabData(
                kind = raw.kind,
                songs = sortSongsByOption(raw.songs, appearance.libSortLocal),
                liked = sortSongsByOption(raw.liked, appearance.libSortLocal),
                albums = raw.albums,
                artists = sortArtistsByOption(raw.artists, appearance.libSortLocal),
                playlists = sortPlaylistsByOption(raw.playlists, appearance.libSortLocal),
            )
        }
    }
    val sortedCachedShelf = remember(shelfData, tab, appearance.libSortDownloads) {
        shelfData?.takeIf { tab == LibraryTab.Cached }?.let { raw ->
            ShelfTabData(
                kind = raw.kind,
                songs = sortSongsByOption(raw.songs, appearance.libSortDownloads),
                liked = sortSongsByOption(raw.liked, appearance.libSortDownloads),
                albums = raw.albums,
                artists = sortArtistsByOption(raw.artists, appearance.libSortDownloads),
                playlists = sortPlaylistsByOption(raw.playlists, appearance.libSortDownloads),
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LibraryScaffold(
            title = stringResource(R.string.filter_library),
            subtitle = null,
            searchPlaceholder = when (tab) {
                LibraryTab.Local -> stringResource(R.string.library_local_search)
                LibraryTab.Cached -> stringResource(R.string.library_cached_search)
                else -> stringResource(R.string.library_all_search)
            },
            query = query,
            onQueryChange = { query = it },
            listState = listState,
            glassState = glassState,
            collapseProvider = { collapse.value },
            pureBlack = pureBlack,
            trailing = {
                val (anchorMod, openPopup) = rememberProfilePopupAnchor(
                    anchorId = "library",
                    navController = navController,
                    popupSheets = menuState,
                    showEditHome = false,
                )
                SearchAvatar(
                    imageUrl = profilePicStr.ifBlank { null },
                    onClick = openPopup,
                    modifier = anchorMod,
                )
            },
            bottomInset = bottomInset,
        ) {
            item(key = "tabs") {
                LibraryTabChips(
                    selected = tab,
                    onSelect = { tab = it },
                    modifier = Modifier.padding(horizontal = SearchHorizontalPadding),
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (query.text.isNotBlank()) {
                librarySearchResults(
                    results = results,
                    query = query.text,
                    onOpen = { item ->
                        if (shelfData != null) {
                            openShelfResult(item, shelfData, navController, playerConnection)
                        } else {
                            openLibraryItem(item, navController, playerConnection, songs)
                        }
                    },
                )
                return@LibraryScaffold
            }

            if (appearance.libHeaderStyle != "NONE") {
                val activeSongs: List<Song> = when (tab) {
                    LibraryTab.Local -> sortedLocalShelf?.songs.orEmpty()
                    LibraryTab.Cached -> sortedCachedShelf?.songs.orEmpty()
                    else -> songs
                }
                val sectionTitle = activeTabTitle
                val sectionCountLabel = when (tab) {
                    LibraryTab.Playlists -> "${playlists.size} плейлистов"
                    LibraryTab.Albums -> "${albums.size} альбомов"
                    LibraryTab.Artists -> "${artists.size} артистов"
                    else -> {
                        val totalSecs = activeSongs.sumOf { it.song.duration.coerceAtLeast(0) }
                        val dur = if (totalSecs >= 3600) "${totalSecs / 3600} ч ${(totalSecs % 3600) / 60} мин" else "${totalSecs / 60} мин"
                        "${activeSongs.size} треков • $dur"
                    }
                }
                val sectionCover = when (tab) {
                    LibraryTab.Playlists -> playlists.firstOrNull()?.thumbnails?.firstOrNull()
                    LibraryTab.Albums -> albums.firstOrNull()?.album?.thumbnailUrl
                    LibraryTab.Artists -> artists.firstOrNull()?.artist?.thumbnailUrl
                    else -> activeSongs.firstOrNull { !it.song.thumbnailUrl.isNullOrEmpty() }?.song?.thumbnailUrl
                }
                item(key = "section_banner_${tab.name}_${appearance.libHeaderStyle}") {
                    LibrarySectionBannerHeader(
                        title = sectionTitle,
                        stats = sectionCountLabel,
                        coverUrl = sectionCover,
                        style = appearance.libHeaderStyle,
                        showStats = appearance.libHeaderShowStats,
                        showPlay = appearance.libHeaderShowPlay,
                        showShuffle = appearance.libHeaderShowShuffle,
                        showDownloadAll = appearance.libHeaderShowDownloadAll,
                        onPlay = {
                            if (activeSongs.isNotEmpty()) {
                                playerConnection?.playQueue(ListQueue(title = sectionTitle, items = activeSongs.map { it.toMediaItem() }))
                            }
                        },
                        onShuffle = {
                            if (activeSongs.isNotEmpty()) {
                                playerConnection?.playQueue(ListQueue(title = sectionTitle, items = activeSongs.shuffled().map { it.toMediaItem() }))
                            }
                        },
                        onDownloadAll = { downloadSongsBatch(context, activeSongs) },
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            when (tab) {
                LibraryTab.All -> {
                    libraryProgressCards(downloads, localImports, openTransfer)
                    libraryAllTab(
                        pinnedItems = pinnedItems,
                        songs = songs,
                        artists = artists.size,
                        artistCovers = artists.take(4).map { it.artist.thumbnailUrl },
                        albums = albums.size,
                        albumCovers = albums.take(4).map { it.album.thumbnailUrl },
                        playlists = playlists.size,
                        playlistCovers = playlists.take(2).flatMap { it.thumbnails },
                        likedSongs = likedSongs,
                        importBanner = if (!hideImportBanner || importProgress.isRunning) {
                            {
                                LibraryImportBanner(
                                    progress = importProgress,
                                    onOpenSheet = openImportSheet,
                                    onOpenProgress = openImportProgress,
                                    onDismiss = { onHideImportBannerChange(true) },
                                    modifier = Modifier.padding(horizontal = SearchHorizontalPadding),
                                )
                            }
                        } else {
                            null
                        },
                        onOpen = { item -> openLibraryItem(item, navController, playerConnection, songs) },
                        onUnpin = viewModel::unpin,
                        viewMode = appearance.libViewMode,
                        cardSize = appearance.libCardSize,
                        navController = navController,
                    )
                }

                LibraryTab.Playlists -> {
                    val cols = when (appearance.libCardSize) { "SMALL" -> 4; "LARGE" -> 2; else -> 3 }
                    libraryInlineCollectionSection(
                        items = playlists,
                        keyOf = { it.id },
                        titleOf = { it.playlist.name },
                        subtitleOf = { "${it.songCount} треков" },
                        coverOf = { it.thumbnails.firstOrNull() },
                        isGrid = appearance.libViewMode == "GRID",
                        gridCols = cols,
                        round = false,
                        emptyText = "Плейлисты пока не добавлены",
                        onClick = { navController.navigate("local_playlist/${it.id}") },
                        onLongClick = { pl ->
                            menuState.show {
                                PlaylistMenu(playlist = pl, coroutineScope = scope, onDismiss = menuState::dismiss, navController = navController)
                            }
                        },
                    )
                }

                LibraryTab.Albums -> {
                    val cols = when (appearance.libCardSize) { "SMALL" -> 4; "LARGE" -> 2; else -> 3 }
                    libraryInlineCollectionSection(
                        items = albums,
                        keyOf = { it.id },
                        titleOf = { it.title },
                        subtitleOf = { it.artists.joinToString { a -> a.name }.ifBlank { "${it.album.songCount} треков" } },
                        coverOf = { it.album.thumbnailUrl },
                        isGrid = appearance.libViewMode == "GRID",
                        gridCols = cols,
                        round = false,
                        emptyText = "Альбомы пока не добавлены",
                        onClick = { navController.navigate("album/${it.id}") },
                        onLongClick = { al ->
                            menuState.show {
                                AlbumMenu(originalAlbum = al, navController = navController, onDismiss = menuState::dismiss)
                            }
                        },
                    )
                }

                LibraryTab.Artists -> {
                    val cols = when (appearance.libCardSize) { "SMALL" -> 4; "LARGE" -> 2; else -> 3 }
                    libraryInlineCollectionSection(
                        items = artists,
                        keyOf = { it.id },
                        titleOf = { it.artist.name },
                        subtitleOf = { "${it.songCount} треков" },
                        coverOf = { it.artist.thumbnailUrl },
                        isGrid = appearance.libViewMode == "GRID",
                        gridCols = cols,
                        round = true,
                        emptyText = "Артисты пока не добавлены",
                        onClick = { navController.navigate("artist/${it.id}") },
                        onLongClick = { ar ->
                            menuState.show {
                                ArtistMenu(originalArtist = ar, coroutineScope = scope, onDismiss = menuState::dismiss)
                            }
                        },
                    )
                }

                LibraryTab.Local -> {
                    val local = sortedLocalShelf ?: return@LibraryScaffold
                    libraryProgressCards(downloads, localImports, openTransfer)
                    libraryLocalTab(
                        data = local,
                        hasStorageAccess = localActions.hasStorageAccess,
                        onImport = localActions::importFromPhone,
                        onScan = localActions::scanPhone,
                        onManage = {
                            menuState.showManageLocalSheet(
                                viewModel = importViewModel,
                                onRescan = localActions::rescan,
                                onAddFolder = localActions::pickFolder,
                                onRemoveFromList = { menuState.showRemoveLocalSheet(local.files, importViewModel) },
                            )
                        },
                        navController = navController,
                    )
                }

                LibraryTab.Cached -> {
                    val cached = sortedCachedShelf ?: return@LibraryScaffold
                    libraryCachedTab(
                        data = cached,
                        nowPlayingId = { nowPlaying?.value?.id },
                        isPlaying = { isPlaying?.value == true },
                        onPlay = { song -> playShelf(cached, cached.songs.indexOf(song), playerConnection) },
                        onMenu = { song ->
                            menuState.show {
                                SongMenu(originalSong = song, navController = navController, onDismiss = menuState::dismiss)
                            }
                        },
                        onManage = {
                            menuState.showManageCachedSheet(
                                cachedSongs = cached.songs,
                                onClearCache = viewModel::clearCache,
                                onRemove = viewModel::removeFromCache,
                            )
                        },
                        navController = navController,
                    )
                }

                LibraryTab.History -> libraryHistoryTab(historyEvents, nowPlaying, isPlaying, playerConnection, navController)

                LibraryTab.Genres -> libraryGenresTab(genres, navController)

                LibraryTab.Imported -> libraryImportedTab(
                    importProgress = importProgress,
                    services = services,
                    onOpenImportSheet = openImportSheet,
                    onOpenImportProgress = openImportProgress,
                    onOpenSongs = { navController.navigate("library/imported/${it.key}") },
                    onOpenPlaylists = { navController.navigate("library/imported/${it.key}/playlists") },
                    onOpenAlbums = { navController.navigate("library/imported/${it.key}/albums") },
                    onManage = {
                        menuState.showManageImportsSheet(
                            sources = services.filterNot { it.isEmpty }.map { it.source },
                            viewModel = importViewModel,
                            onResyncAll = resyncAll,
                        )
                    },
                )
            }
        }
    }
}

/** The download and local import cards; each only shows while its job runs. */
private fun LazyListScope.libraryProgressCards(
    downloads: TransferBatch,
    localImports: TransferBatch,
    onOpen: (TransferKind) -> Unit,
) {
    item(key = "progress_cards") {
        Column(modifier = Modifier.padding(horizontal = SearchHorizontalPadding)) {
            LibraryProgressCard(stringResource(TransferKind.Downloads.title), downloads, onClick = { onOpen(TransferKind.Downloads) })
            LibraryProgressCard(stringResource(TransferKind.LocalImport.title), localImports, onClick = { onOpen(TransferKind.LocalImport) })
        }
    }
}

private fun LazyListScope.libraryAllTab(
    pinnedItems: List<CatalogItem>,
    songs: List<Song>,
    artists: Int,
    artistCovers: List<String?>,
    albums: Int,
    albumCovers: List<String?>,
    playlists: Int,
    playlistCovers: List<String?>,
    likedSongs: List<Song>,
    importBanner: (@Composable () -> Unit)?,
    onOpen: (CatalogItem) -> Unit,
    onUnpin: (String) -> Unit,
    viewMode: String,
    cardSize: String,
    navController: NavController,
) {
    // even in a library with nothing in it since that's when it matters most, it opens the import sheet and is the import's progress bar while one runs
    if (importBanner != null) {
        item(key = "import_banner") {
            importBanner()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // A completely empty library gets one honest message instead of four zero-count cards.
    if (songs.isEmpty() && albums == 0 && artists == 0 && playlists == 0 && pinnedItems.isEmpty()) {
        item(key = "empty") { LibraryEmptyState(text = stringResource(R.string.library_empty_import)) }
        return
    }

    // pinned disappears entirely when nothing is pinned instead of showing an empty grid of placeholders which on a fresh install would be the frist thing on screen
    if (pinnedItems.isNotEmpty()) {
        item(key = "pinned_header") {
            LibrarySectionTitle(stringResource(R.string.library_pinned))
            Spacer(modifier = Modifier.height(12.dp))
            LibraryRule()
            Spacer(modifier = Modifier.height(16.dp))
        }
        item(key = "pinned_grid") {
            // chunked rows rather than a nested lazy grid, a scrolling grid inside a scrolling column has no bounded height and nine items never need their own scroller
            BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(horizontal = SearchHorizontalPadding)) {
                // three across on a phone held upright; on its side three filled the width and each tile was taller than the screen
                val columns = ceil((maxWidth + PinnedGap) / (PinnedTileMax + PinnedGap)).toInt().coerceIn(3, 9)
                Column(verticalArrangement = Arrangement.spacedBy(PinnedGap)) {
                    pinnedItems.take(9).chunked(columns).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(PinnedGap)) {
                            row.forEach { item ->
                                LibraryPinnedTile(
                                    thumbnailUrl = item.thumbnail,
                                    sharedElementKey = com.mochyy.mochymusic.ui.component.coverTransitionKey(item),
                                    onClick = { onOpen(item) },
                                    onLongClick = { onUnpin(item.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            // Keeps the last row's tiles the same size as a full row's.
                            repeat(columns - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            LibraryRule()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // the cards are blocks the page lets you arrange: hold one to move it, drag its corner to resize it
    item(key = "blocks") {
        val dislikeVersion by com.mochyy.mochymusic.utils.NotRecommended.version.collectAsState()
        val dislikes = remember(dislikeVersion) { com.mochyy.mochymusic.utils.NotRecommended.entries() }
        val songsTitle = stringResource(R.string.songs)
        val playlistsTitle = stringResource(R.string.playlists)
        val albumsTitle = stringResource(R.string.albums)
        val artistsTitle = stringResource(R.string.artists)
        val recentTitle = stringResource(R.string.library_recently_added)
        val likedTitle = stringResource(R.string.liked)
        val dislikesTitle = stringResource(R.string.dislikes_card)
        if (viewMode == "LIST") {
            Column(modifier = Modifier.fillMaxWidth()) {
                LibraryListRow(songsTitle, "${songs.size}", songs.firstOrNull()?.song?.thumbnailUrl, { navController.navigate("library/songs") }, {})
                LibraryListRow(playlistsTitle, "$playlists", playlistCovers.firstOrNull(), { navController.navigate("library/playlists") }, {})
                LibraryListRow(albumsTitle, "$albums", albumCovers.firstOrNull(), { navController.navigate("library/albums") }, {})
                LibraryListRow(artistsTitle, "$artists", artistCovers.firstOrNull(), { navController.navigate("library/artists") }, {}, round = true)
                if (songs.isNotEmpty()) {
                    LibraryListRow(recentTitle, "${songs.size}", songs.firstOrNull()?.song?.thumbnailUrl, { navController.navigate("library/added") }, {})
                }
                if (likedSongs.isNotEmpty()) {
                    LibraryListRow(likedTitle, "${likedSongs.size}", likedSongs.firstOrNull()?.song?.thumbnailUrl, { navController.navigate("auto_playlist/liked") }, {})
                }
                LibraryListRow(dislikesTitle, "${dislikes.size}", dislikes.firstOrNull()?.thumbnail, { navController.navigate("dislikes") }, {})
            }
        } else if (cardSize == "SMALL" || cardSize == "LARGE") {
            val cols = if (cardSize == "SMALL") 3 else 2
            val smallCards = buildList {
                add(Triple(songsTitle, "${songs.size}", songs.firstOrNull()?.song?.thumbnailUrl) to { navController.navigate("library/songs") })
                add(Triple(playlistsTitle, "$playlists", playlistCovers.firstOrNull()) to { navController.navigate("library/playlists") })
                add(Triple(albumsTitle, "$albums", albumCovers.firstOrNull()) to { navController.navigate("library/albums") })
                add(Triple(artistsTitle, "$artists", artistCovers.firstOrNull()) to { navController.navigate("library/artists") })
                if (songs.isNotEmpty()) add(Triple(recentTitle, "${songs.size}", songs.firstOrNull()?.song?.thumbnailUrl) to { navController.navigate("library/added") })
                if (likedSongs.isNotEmpty()) add(Triple(likedTitle, "${likedSongs.size}", likedSongs.firstOrNull()?.song?.thumbnailUrl) to { navController.navigate("auto_playlist/liked") })
                add(Triple(dislikesTitle, "${dislikes.size}", dislikes.firstOrNull()?.thumbnail) to { navController.navigate("dislikes") })
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = SearchHorizontalPadding),
            ) {
                smallCards.chunked(cols).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { (meta, click) ->
                            LibraryCategoryCard(
                                title = meta.first,
                                count = meta.second.toIntOrNull() ?: 0,
                                covers = listOf(meta.third),
                                onClick = click,
                                roundCovers = meta.first == artistsTitle,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(cols - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        } else {
            val blocks = buildList {
                add(LibraryBlock("songs") { m ->
                    LibraryCategoryCard(songsTitle, songs.size, songs.take(4).map { it.song.thumbnailUrl }, { navController.navigate("library/songs") }, m)
                })
                add(LibraryBlock("playlists") { m ->
                    LibraryCategoryCard(playlistsTitle, playlists, playlistCovers, { navController.navigate("library/playlists") }, m)
                })
                add(LibraryBlock("albums") { m ->
                    LibraryCategoryCard(albumsTitle, albums, albumCovers, { navController.navigate("library/albums") }, m)
                })
                add(LibraryBlock("artists") { m ->
                    LibraryCategoryCard(artistsTitle, artists, artistCovers, { navController.navigate("library/artists") }, m, roundCovers = true)
                })
                if (songs.isNotEmpty()) {
                    add(LibraryBlock("recent") { m ->
                        LibraryWideCard(
                            title = recentTitle,
                            count = songs.size,
                            covers = songs.take(4).map { it.song.thumbnailUrl },
                            onClick = { navController.navigate("library/added") },
                            modifier = m,
                        )
                    })
                }
                if (likedSongs.isNotEmpty()) {
                    add(LibraryBlock("liked") { m ->
                        LibraryWideCard(
                            title = likedTitle,
                            count = likedSongs.size,
                            covers = likedSongs.take(4).map { it.song.thumbnailUrl },
                            onClick = { navController.navigate("auto_playlist/liked") },
                            sharedElementKey = "playlist-liked",
                            art = { LikedCover(it) },
                            modifier = m,
                        )
                    })
                }
                // the songs marked "don't recommend", always there so the page can be reached
                add(LibraryBlock("dislikes") { m ->
                    LibraryWideCard(
                        title = dislikesTitle,
                        count = dislikes.size,
                        covers = dislikes.take(4).mapNotNull { it.thumbnail },
                        onClick = { navController.navigate("dislikes") },
                        modifier = m,
                    )
                })
            }
            LibraryBlocksGrid(blocks)
        }
    }
}

@Composable
private fun LibrarySectionBannerHeader(
    title: String,
    stats: String,
    coverUrl: String?,
    style: String,
    showStats: Boolean,
    showPlay: Boolean,
    showShuffle: Boolean,
    showDownloadAll: Boolean,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    onDownloadAll: () -> Unit,
) {
    val appearance = LocalGeneAppearance.current
    val dark = com.mochyy.mochymusic.ui.theme.AppPalette.dark
    val ink = AppearanceStore.resolvedText(appearance, dark)
    val accent = AppearanceStore.resolvedAccent(appearance, dark)
    val surface = AppearanceStore.resolvedSurface(appearance, dark)
    val isFull = style == "FULL"

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SearchHorizontalPadding)
            .clip(RoundedCornerShape(if (isFull) 20.dp else 14.dp))
            .background(
                if (isFull) {
                    Brush.linearGradient(listOf(accent.copy(alpha = 0.22f), surface.copy(alpha = 0.92f)))
                } else {
                    Brush.linearGradient(listOf(surface.copy(alpha = 0.55f), surface.copy(alpha = 0.55f)))
                },
            )
            .padding(horizontal = 14.dp, vertical = if (isFull) 14.dp else 10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (isFull) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ink.copy(alpha = 0.08f)),
                ) {
                    if (!coverUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = coverUrl.resize(200, 200),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(painterResource(R.drawable.library_music), null, tint = ink.copy(alpha = 0.6f), modifier = Modifier.size(22.dp))
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = ink,
                    fontSize = if (isFull) 17.sp else 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (showStats && stats.isNotBlank()) {
                    Text(
                        text = stats,
                        color = ink.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (showPlay || showShuffle || showDownloadAll) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showPlay) {
                    BannerActionPill(
                        label = "Слушать",
                        iconRes = R.drawable.play,
                        bg = accent,
                        fg = Color.Black,
                        onClick = onPlay,
                    )
                }
                if (showShuffle) {
                    BannerActionPill(
                        label = "Перемешать",
                        iconRes = R.drawable.shuffle,
                        bg = ink.copy(alpha = 0.12f),
                        fg = ink,
                        onClick = onShuffle,
                    )
                }
                if (showDownloadAll) {
                    BannerActionPill(
                        label = "Скачать всё",
                        iconRes = R.drawable.download,
                        bg = ink.copy(alpha = 0.12f),
                        fg = ink,
                        onClick = onDownloadAll,
                    )
                }
            }
        }
    }
}

@Composable
private fun BannerActionPill(
    label: String,
    iconRes: Int,
    bg: Color,
    fg: Color,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp),
    ) {
        Icon(painterResource(iconRes), contentDescription = label, tint = fg, modifier = Modifier.size(14.dp))
        Text(text = label, color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

private fun <T> LazyListScope.libraryInlineCollectionSection(
    items: List<T>,
    keyOf: (T) -> String,
    titleOf: (T) -> String,
    subtitleOf: (T) -> String,
    coverOf: (T) -> String?,
    isGrid: Boolean,
    gridCols: Int,
    round: Boolean,
    emptyText: String,
    onClick: (T) -> Unit,
    onLongClick: (T) -> Unit,
) {
    if (items.isEmpty()) {
        item(key = "inline_empty") { LibraryEmptyState(text = emptyText) }
        return
    }
    if (!isGrid) {
        items(items.size, key = { keyOf(items[it]) }) { idx ->
            val entry = items[idx]
            LibraryListRow(
                title = titleOf(entry),
                subtitle = subtitleOf(entry),
                thumbnailUrl = coverOf(entry),
                onClick = { onClick(entry) },
                onLongClick = { onLongClick(entry) },
                round = round,
            )
        }
    } else {
        val rows = items.chunked(gridCols.coerceIn(2, 4))
        items(rows.size, key = { "grid_${keyOf(rows[it].first())}" }) { idx ->
            val chunk = rows[idx]
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SearchHorizontalPadding, vertical = 6.dp),
            ) {
                chunk.forEach { entry ->
                    Column(
                        horizontalAlignment = if (round) Alignment.CenterHorizontally else Alignment.Start,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onClick(entry) },
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(if (round) CircleShape else RoundedCornerShape(14.dp))
                                .background(com.mochyy.mochymusic.ui.theme.AppPalette.ink.copy(alpha = 0.08f)),
                        ) {
                            val url = coverOf(entry)
                            if (!url.isNullOrBlank()) {
                                AsyncImage(
                                    model = url.resize(300, 300),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(
                                    painter = painterResource(if (round) R.drawable.person else R.drawable.music_note),
                                    contentDescription = null,
                                    tint = com.mochyy.mochymusic.ui.theme.AppPalette.ink.copy(alpha = 0.45f),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = titleOf(entry),
                            color = com.mochyy.mochymusic.ui.theme.AppPalette.ink,
                            fontSize = if (gridCols >= 4) 11.5.sp else 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subtitleOf(entry),
                            color = com.mochyy.mochymusic.ui.theme.AppPalette.ink.copy(alpha = 0.56f),
                            fontSize = if (gridCols >= 4) 10.sp else 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                repeat(gridCols - chunk.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

// a song found on the local or cached tab plays among that tab's songs from what's on this phone, not as a radio that needs a connection
private fun openShelfResult(
    item: CatalogItem,
    shelf: ShelfTabData,
    navController: NavController,
    playerConnection: com.mochyy.mochymusic.playback.PlayerConnection?,
) {
    val index = if (item is SongItem) shelf.songs.indexOfFirst { it.id == item.id } else -1
    if (index < 0) {
        openLibraryItem(item, navController, playerConnection, shelf.songs)
        return
    }
    playShelf(shelf, index, playerConnection)
}

/** The shelf's songs as one queue, in the order the tab shows them, starting at [startIndex]. */
private fun playShelf(
    shelf: ShelfTabData,
    startIndex: Int,
    playerConnection: com.mochyy.mochymusic.playback.PlayerConnection?,
) {
    playerConnection?.playQueue(
        ListQueue(
            title = shelf.kind.label,
            items = shelf.songs.map { it.toMediaItem() },
            startIndex = startIndex.coerceAtLeast(0),
        ),
    )
}
