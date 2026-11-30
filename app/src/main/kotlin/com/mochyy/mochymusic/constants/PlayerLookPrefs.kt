// PlayerLookPrefs.kt
//
// What the "Player" block of the customisation page chooses besides the background and the seek bar, which keep their own keys.

package com.mochyy.mochymusic.constants

import androidx.datastore.preferences.core.stringPreferencesKey

/** where the song's title and artist sit over the player's controls */
enum class PlayerTitleAlign { START, CENTER, END }

val PlayerTitleAlignKey = stringPreferencesKey("playerTitleAlign")

/** the shape behind the play button; PLAIN is just the glyph */
enum class PlayButtonShape { CIRCLE, SQUARE, PLAIN }

val PlayButtonShapeKey = stringPreferencesKey("playButtonShape")

/** how much each row of the queue shows */
enum class PlayerQueueStyle { NORMAL, EXPANDED }

val PlayerQueueStyleKey = stringPreferencesKey("playerQueueStyle")
