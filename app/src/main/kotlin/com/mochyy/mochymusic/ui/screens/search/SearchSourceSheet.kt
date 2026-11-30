// the places to search as a sheet from the bottom: each service's picture and name, a tick on the one in use

package com.mochyy.mochymusic.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.ui.component.RemoteFocus

/**
 * One block beside the search field holding two buttons: the place being searched (its own picture)
 * and the song listener (Shazam's). Both logos are the same size.
 */
@Composable
internal fun SearchSourcePill(
    current: SearchSourceChoice?,
    onSource: () -> Unit,
    onShazam: () -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .size(width = if (current != null) 112.dp else 56.dp, height = SearchFieldHeight)
            .clip(RoundedCornerShape(SearchFieldHeight / 2))
            .background(SearchColors.Field),
    ) {
        if (current != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus, onClick = onSource),
            ) {
                SearchSourceLogo(current, 28.dp)
            }
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus, onClick = onShazam),
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(R.drawable.shazam_logo),
                contentDescription = androidx.compose.ui.res.stringResource(R.string.shazam_cd),
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SearchSourceSheet(
    choices: List<SearchSourceChoice>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF0B0B0B),
        contentColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF1C1C1E))
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
            ) {
                choices.forEachIndexed { index, choice ->
                    val on = index == selected
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus) { onSelect(index) }
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                    ) {
                        SearchSourceLogo(choice, 36.dp)
                        Spacer(Modifier.width(20.dp))
                        Text(
                            text = choice.label,
                            fontSize = 20.sp,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                        )
                        if (on) {
                            Icon(painterResource(R.drawable.check), contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                    }
                }
            }
        }
    }
}
