package com.example.holdingsapp.ui

import com.example.domain.model.PortfolioData

/**
 * Represents the different states for the Holdings screen UI.
 */
sealed class HoldingsUiState {
    object Loading : HoldingsUiState()

    data class Success(val portfolioData: PortfolioData) : HoldingsUiState()

    data class Error(val message: String) : HoldingsUiState()
}
