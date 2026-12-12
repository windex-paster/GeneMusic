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

// ---- the Gene player (its own look, its own settings: no other player reads these) ----

/** what lies behind the Gene player */
enum class GeneBackdrop { NONE, TINT, COMBINED, COVER, COLOR }

val GeneBackdropKey = stringPreferencesKey("geneBackdrop")

/** the Gene player's seek bar, kept apart from the flagship's */
val GeneSeekBarStyleKey = stringPreferencesKey("geneSeekBarStyle")

/** the button in each place of the Gene player, as "place=button;place=button"; a place with none says "none" */
val GeneSlotsKey = stringPreferencesKey("geneSlots")

/** the button in each place of the Gene 2 player, as "place=button;place=button"; a place with none says "none" */
val GeneV2SlotsKey = stringPreferencesKey("geneV2Slots")
