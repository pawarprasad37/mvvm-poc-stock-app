package com.example.holdingsapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.usecase.GetHoldingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/**
 * The ViewModel for the Holdings screen.
 */
@HiltViewModel
class HoldingsViewModel @Inject constructor(
    private val getHoldingsUseCase: GetHoldingsUseCase
) : ViewModel() {

    // A private MutableStateFlow to hold the UI state. This is the "source of truth".
    private val _uiState = MutableStateFlow<HoldingsUiState>(HoldingsUiState.Loading)
    // An immutable StateFlow exposed to the UI. The UI observes this for state updates.
    // This prevents the UI from being able to directly modify the state.
    val uiState: StateFlow<HoldingsUiState> = _uiState.asStateFlow()

    init {
        fetchHoldings()
    }

    /**
     * Fetches the holdings data by invoking the use case.
     */
    private fun fetchHoldings() {
        getHoldingsUseCase().onEach { result ->
            result.onSuccess { portfolioData ->
                _uiState.value = HoldingsUiState.Success(portfolioData)
            }.onFailure { throwable ->
                _uiState.value = HoldingsUiState.Error(throwable.message ?: "An unknown error occurred")
            }
        }.launchIn(viewModelScope)
    }
}
