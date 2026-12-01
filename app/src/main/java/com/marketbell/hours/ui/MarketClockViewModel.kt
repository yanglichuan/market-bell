package com.marketbell.hours.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marketbell.hours.model.MainTab
import com.marketbell.hours.model.MarketFilter
import com.marketbell.hours.model.ReferenceZone
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant

class MarketClockViewModel : ViewModel() {
    private val nowState = MutableStateFlow(Instant.now())
    val now: StateFlow<Instant> = nowState.asStateFlow()

    private val referenceState = MutableStateFlow(ReferenceZone.DEVICE)
    val reference: StateFlow<ReferenceZone> = referenceState.asStateFlow()

    private val extendedState = MutableStateFlow(false)
    val extended: StateFlow<Boolean> = extendedState.asStateFlow()

    private val tabState = MutableStateFlow(MainTab.NOW)
    val tab: StateFlow<MainTab> = tabState.asStateFlow()

    private val selectedState = MutableStateFlow<String?>(null)
    val selectedId: StateFlow<String?> = selectedState.asStateFlow()

    private val filterState = MutableStateFlow(MarketFilter.ALL)
    val filter: StateFlow<MarketFilter> = filterState.asStateFlow()

    init {
        viewModelScope.launch {
            while (isActive) {
                nowState.value = Instant.now()
                delay(1_000)
            }
        }
    }

    fun setReference(zone: ReferenceZone) {
        referenceState.value = zone
    }

    fun setExtended(value: Boolean) {
        extendedState.value = value
    }

    fun setTab(tab: MainTab) {
        tabState.value = tab
    }

    fun select(id: String?) {
        selectedState.value = id
    }

    fun setFilter(filter: MarketFilter) {
        filterState.value = filter
    }
}
