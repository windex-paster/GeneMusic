// WaveViewModel.kt

package com.mochyy.mochymusic.ui.screens.wave

import androidx.lifecycle.ViewModel
import com.mochyy.mochymusic.module.BrowsableSourceModule
import com.mochyy.mochymusic.modules.ModuleEntry
import com.mochyy.mochymusic.modules.SourceModules
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class WaveViewModel @Inject constructor(
    private val sourceModules: SourceModules,
) : ViewModel() {
    /** the first installed service that has a wave of its own, null when there isn't one */
    fun module(): BrowsableSourceModule? = sourceModules.browsable().firstOrNull { it.waveSpec != null }

    /** every module as the settings show it; it moves whenever one is switched on or off */
    val entries: StateFlow<List<ModuleEntry>> = sourceModules.entries

    /** whether the person has [module] switched on in the modules */
    fun isOn(module: BrowsableSourceModule): Boolean = sourceModules.isEnabled(module.info.id)
}
