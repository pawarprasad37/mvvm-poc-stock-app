package com.example.domain.model

/**
 * Represents the user's entire portfolio, including the list of holdings
 * and the calculated summary values.
 */
data class PortfolioData(
    val holdings: List<HoldingItem>,
    val currentValue: Double,
    val totalInvestment: Double,
    val totalPandL: Double,
    val todaysPandL: Double
)

/**
 * Represents a single holding along with its calculated profit and loss.
 */
data class HoldingItem(
    val holding: Holding,
    val profitAndLoss: Double
)
