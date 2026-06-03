package com.flowpilot.flowpilotmobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flowpilot.flowpilotmobile.data.MarketItem
import com.flowpilot.flowpilotmobile.data.MarketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MarketUiState(
    val items: List<MarketItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val lastUpdated: String = ""
)

class MarketViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MarketUiState())
    val uiState: StateFlow<MarketUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            MarketRepository.fetchMarketData()
                .onSuccess { items ->
                    _uiState.update {
                        it.copy(
                            items       = items,
                            isLoading   = false,
                            lastUpdated = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error     = e.localizedMessage ?: "Failed to load market data"
                        )
                    }
                }
        }
    }
}
