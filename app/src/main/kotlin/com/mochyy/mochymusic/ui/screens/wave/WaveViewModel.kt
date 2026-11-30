// WaveViewModel.kt

package com.mochyy.mochymusic.ui.screens.wave

import androidx.lifecycle.ViewModel
import com.mochyy.mochymusic.module.BrowsableSourceModule
import com.mochyy.mochymusic.modules.SourceModules
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class WaveViewModel @Inject constructor(
    private val sourceModules: SourceModules,
) : ViewModel() {
    /** the first service on that has a wave of its own, null when there isn't one */
    fun module(): BrowsableSourceModule? = sourceModules.browsable().firstOrNull { it.waveSpec != null }
}
