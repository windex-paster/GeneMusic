// WaveViewModel.kt

package com.mochyy.mochymusic.ui.screens.wave

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mochyy.mochymusic.module.BrowsableSourceModule
import com.mochyy.mochymusic.module.SearchHit
import com.mochyy.mochymusic.modules.ModuleEntry
import com.mochyy.mochymusic.modules.SourceModules
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChartTabState(
    val loading: Boolean = false,
    val hits: List<SearchHit> = emptyList(),
    val error: String? = null,
)

@HiltViewModel
class WaveViewModel @Inject constructor(
    private val sourceModules: SourceModules,
) : ViewModel() {
    /** the first installed service that has a wave of its own, null when there isn't one */
    fun module(): BrowsableSourceModule? = sourceModules.browsable().firstOrNull { it.waveSpec != null }

    /** the first installed service that provides charts (e.g. Yandex Music), null when there isn't one */
    fun chartModule(): BrowsableSourceModule? = sourceModules.browsable().firstOrNull { it.chartTabs.isNotEmpty() }

    /** every module as the settings show it; it moves whenever one is switched on or off */
    val entries: StateFlow<List<ModuleEntry>> = sourceModules.entries

    /** whether the person has [module] switched on in the modules */
    fun isOn(module: BrowsableSourceModule): Boolean = sourceModules.isEnabled(module.info.id)

    private val _chartStates = MutableStateFlow<Map<String, ChartTabState>>(emptyMap())
    val chartStates: StateFlow<Map<String, ChartTabState>> = _chartStates.asStateFlow()

    fun loadChart(module: BrowsableSourceModule, chartId: String, force: Boolean = false) {
        val key = "${module.info.id}:$chartId"
        val existing = _chartStates.value[key]
        if (!force && existing != null && (existing.loading || existing.hits.isNotEmpty())) return

        _chartStates.update { it + (key to ChartTabState(loading = true, hits = existing?.hits.orEmpty())) }
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching { module.chartTracks(chartId, limit = 30) }
            _chartStates.update { map ->
                val next = result.fold(
                    onSuccess = { hits -> ChartTabState(loading = false, hits = hits, error = null) },
                    onFailure = { err -> ChartTabState(loading = false, hits = emptyList(), error = err.message ?: "Error") },
                )
                map + (key to next)
            }
        }
    }
}
