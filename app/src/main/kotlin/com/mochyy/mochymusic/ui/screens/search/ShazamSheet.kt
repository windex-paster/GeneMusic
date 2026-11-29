// the sheet that listens for a song playing nearby, names it, and offers to search for it

package com.mochyy.mochymusic.ui.screens.search

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.recognition.MusicRecognitionService
import com.music.shazamkit.models.RecognitionStatus
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ShazamSheet(onSearch: (String) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(MusicRecognitionService.hasRecordPermission(context)) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    var attempt by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf<RecognitionStatus>(RecognitionStatus.Ready) }

    LaunchedEffect(Unit) { if (!granted) permission.launch(Manifest.permission.RECORD_AUDIO) }
    // ten seconds of the microphone, then the answer; closing the sheet stops the listening
    LaunchedEffect(granted, attempt) {
        if (!granted) return@LaunchedEffect
        MusicRecognitionService.reset()
        status = RecognitionStatus.Listening
        val follow = launch { MusicRecognitionService.recognitionStatus.collect { status = it } }
        val done = MusicRecognitionService.recognize(context)
        follow.cancel()
        status = done
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF0B0B0B),
        contentColor = Color.White,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            val current = status
            when {
                !granted -> {
                    Spacer(Modifier.height(16.dp))
                    Message(stringResource(R.string.shazam_no_permission))
                    Spacer(Modifier.height(24.dp))
                    SheetButton(stringResource(R.string.shazam_grant), filled = true) { permission.launch(Manifest.permission.RECORD_AUDIO) }
                }
                current is RecognitionStatus.Success -> {
                    val found = current.result
                    AsyncImage(
                        model = found.coverArtHqUrl ?: found.coverArtUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(160.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFF1C1C1E)),
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(found.title, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Text(found.artist, fontSize = 16.sp, color = Color.White.copy(alpha = 0.6f), textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SheetButton(stringResource(R.string.shazam_close)) { onDismiss() }
                        SheetButton(stringResource(R.string.shazam_search), filled = true) { onSearch("${found.artist} ${found.title}") }
                    }
                }
                current is RecognitionStatus.NoMatch || current is RecognitionStatus.Error -> {
                    Spacer(Modifier.height(16.dp))
                    Message(if (current is RecognitionStatus.NoMatch) current.message else (current as RecognitionStatus.Error).message)
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SheetButton(stringResource(R.string.shazam_close)) { onDismiss() }
                        SheetButton(stringResource(R.string.shazam_retry), filled = true) { attempt++ }
                    }
                }
                else -> {
                    val pulse by rememberInfiniteTransition(label = "shazamPulse").animateFloat(
                        initialValue = 0.9f,
                        targetValue = 1.12f,
                        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
                        label = "shazamScale",
                    )
                    Spacer(Modifier.height(16.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(120.dp).scale(pulse).clip(CircleShape).background(Color(0xFF1C1C1E)),
                    ) {
                        Icon(painterResource(R.drawable.shazam_glyph), contentDescription = null, tint = Color.White, modifier = Modifier.size(56.dp))
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(
                        stringResource(if (current is RecognitionStatus.Processing) R.string.shazam_processing else R.string.shazam_listening),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(32.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Message(text: String) {
    Text(text, fontSize = 16.sp, color = Color.White.copy(alpha = 0.8f), textAlign = TextAlign.Center)
}

@Composable
private fun SheetButton(text: String, filled: Boolean = false, onClick: () -> Unit) {
    Text(
        text = text,
        color = if (filled) Color.Black else Color.White,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (filled) Color.White else Color(0xFF262626))
            .clickable(onClick = onClick)
            .padding(horizontal = 28.dp, vertical = 14.dp),
    )
}
