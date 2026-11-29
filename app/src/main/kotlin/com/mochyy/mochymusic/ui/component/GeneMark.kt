// the brand mark every screen draws: the picture of whichever launcher icon is picked, on a see-through background

package com.mochyy.mochymusic.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.mochyy.mochymusic.utils.AppIcons

/** the picked icon's mark; it keeps its own colours, so it's drawn with no tint */
@Composable
fun geneMarkPainter(): Painter {
    val icon by AppIcons.live(LocalContext.current.applicationContext)
    return painterResource(icon.mark)
}
