package com.example.domain.usecase

import com.example.domain.model.Holding
import com.example.domain.model.HoldingItem
import com.example.domain.model.PortfolioData
import com.example.domain.repository.HoldingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Use case for fetching and processing the user's portfolio data.
 */
class GetHoldingsUseCase @Inject constructor(
    private val holdingsRepository: HoldingsRepository
) {

    operator fun invoke(): Flow<Result<PortfolioData>> {
        // The `map` operator is applied to the Flow. For each emission from the repository's
        // flow, this block will be executed.
        return holdingsRepository.getHoldings().map { result ->
            // The `Result.map` extension function is a clean way to process the success case.
            // If the result is a success, it applies the transformation. If it's a failure,
            // it passes the failure through without executing the lambda.
            result.map { holdings ->
                calculatePortfolioData(holdings)
            }
        }
    }

    private fun calculatePortfolioData(holdings: List<Holding>): PortfolioData {
        // 1. Create the list of HoldingItems with individual P&L
        val holdingItems = holdings.map { holding ->
            // Individual P&L = (Current Price - Average Price) * Quantity
            val pnl = (holding.ltp - holding.avgPrice) * holding.quantity
            HoldingItem(holding, pnl)
        }

        // 2. Calculate summary values
        // Current Value = Sum of (LTP * Quantity) for all holdings
        val currentValue = holdings.sumOf { it.ltp * it.quantity }
        // Total Investment = Sum of (Average Price * Quantity) for all holdings
        val totalInvestment = holdings.sumOf { it.avgPrice * it.quantity }
        // Total P&L = Current Value - Total Investment
        val totalPandL = currentValue - totalInvestment
        // Today's P&L = Sum of ((Close Price - LTP) * Quantity) for all holdings
        val todaysPandL = holdings.sumOf { (it.close - it.ltp) * it.quantity }

        // 3. Return the complete portfolio data object
        return PortfolioData(
            holdings = holdingItems,
            currentValue = currentValue,
            totalInvestment = totalInvestment,
            totalPandL = totalPandL,
            todaysPandL = todaysPandL
        )
    }
}
