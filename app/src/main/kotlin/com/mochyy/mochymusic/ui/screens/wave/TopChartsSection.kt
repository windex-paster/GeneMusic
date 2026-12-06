package com.mochyy.mochymusic.ui.screens.wave

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.extensions.toMediaItem
import com.mochyy.mochymusic.extensions.togglePlayPause
import com.mochyy.mochymusic.module.ModuleArt
import com.mochyy.mochymusic.module.SearchHit
import com.mochyy.mochymusic.modules.BrowsedIds
import com.mochyy.mochymusic.playback.queues.ListQueue
import com.mochyy.mochymusic.ui.component.HomeContentInset
import java.io.File

/**
 * Home's "Top charts" shelf backed by the installed Yandex Music module.
 * Automatically hidden whenever the Yandex Music module is disabled or unavailable.
 */
@Composable
fun TopChartsSection(
    viewModel: WaveViewModel = hiltViewModel(),
) {
    val entries by viewModel.entries.collectAsState()
    val module = remember(entries) { viewModel.chartModule() } ?: return
    val isEnabled = remember(entries, module) { viewModel.isOn(module) }
    if (!isEnabled) return

    val tabs = module.chartTabs
    if (tabs.isEmpty()) return

    val playerConnection = LocalPlayerConnection.current ?: return
    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()
    val chartStates by viewModel.chartStates.collectAsState()

    var selectedTabId by rememberSaveable(module.info.id) { mutableStateOf(tabs.first().id) }
    val activeTab = tabs.firstOrNull { it.id == selectedTabId } ?: tabs.first()
    val stateKey = "${module.info.id}:${activeTab.id}"
    val tabState = chartStates[stateKey] ?: ChartTabState(loading = true)
    val iconFile = remember(module) { (module as? ModuleArt)?.icon?.let(::File)?.takeIf { it.exists() } }
    val vpnBlocked = stringResource(R.string.wave_vpn_blocked)
    val chartsTitle = stringResource(R.string.home_top_charts)

    LaunchedEffect(module.info.id, activeTab.id, isEnabled) {
        viewModel.loadChart(module, activeTab.id)
    }

    val ink = MaterialTheme.colorScheme.onBackground
    val pageBg = MaterialTheme.colorScheme.background

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 10.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HomeContentInset),
        ) {
            Text(
                text = chartsTitle,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                ),
                color = ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = stringResource(R.string.home_sub_top_charts),
                style = MaterialTheme.typography.bodyMedium,
                color = ink.copy(alpha = 0.58f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (tabs.size > 1) {
            Spacer(Modifier.height(14.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = HomeContentInset),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(tabs, key = { _, tab -> tab.id }) { _, tab ->
                    val selected = tab.id == activeTab.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                if (selected) ink else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            )
                            .clickable { selectedTabId = tab.id }
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            color = if (selected) pageBg else ink.copy(alpha = 0.85f),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        when {
            tabState.loading && tabState.hits.isEmpty() -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = HomeContentInset),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(4) {
                        ChartCardSkeleton(ink = ink)
                    }
                }
            }
            tabState.hits.isNotEmpty() -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = HomeContentInset),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(tabState.hits, key = { index, hit -> "${activeTab.id}_${index}_${hit.id}" }) { index, hit ->
                        val mediaId = hit.youtubeId ?: BrowsedIds.mediaId(module.info.id, hit.id)
                        val isPlayingThis = mediaMetadata?.id == mediaId
                        ChartTrackCard(
                            hit = hit,
                            iconFile = iconFile,
                            isActive = isPlayingThis,
                            ink = ink,
                            onClick = {
                                if (isPlayingThis) {
                                    playerConnection.player.togglePlayPause()
                                } else {
                                    val queueTitle = if (tabs.size > 1) "$chartsTitle · ${activeTab.label}" else chartsTitle
                                    playerConnection.playQueue(
                                        ListQueue(
                                            title = queueTitle,
                                            items = tabState.hits.map { BrowsedIds.metadataOf(module.info.id, it).toMediaItem() },
                                            startIndex = index,
                                        ),
                                    )
                                }
                            },
                        )
                    }
                }
            }
            else -> {
                val errorText = when {
                    tabState.error?.contains("(451)") == true -> vpnBlocked
                    !tabState.error.isNullOrBlank() -> tabState.error
                    else -> stringResource(R.string.home_charts_empty)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = HomeContentInset),
                ) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = ink.copy(alpha = 0.65f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .clickable { viewModel.loadChart(module, activeTab.id, force = true) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.home_charts_retry),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = ink,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartTrackCard(
    hit: SearchHit,
    iconFile: File?,
    isActive: Boolean,
    ink: Color,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .width(156.dp)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(156.dp)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .then(
                    if (isActive) Modifier.border(2.dp, ink, shape) else Modifier
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (!hit.artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = hit.artworkUrl,
                    contentDescription = hit.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.music_note),
                    contentDescription = null,
                    tint = ink.copy(alpha = 0.35f),
                    modifier = Modifier.size(44.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = hit.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            ),
            color = ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(3.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (iconFile != null) {
                AsyncImage(
                    model = iconFile,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(14.dp)
                        .clip(RoundedCornerShape(3.dp)),
                )
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = hit.artist.ifBlank { "—" },
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = ink.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ChartCardSkeleton(ink: Color) {
    Column(modifier = Modifier.width(156.dp)) {
        Box(
            modifier = Modifier
                .size(156.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(ink.copy(alpha = 0.08f)),
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(14.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(ink.copy(alpha = 0.08f)),
        )
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.52f)
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(ink.copy(alpha = 0.05f)),
        )
    }
}
