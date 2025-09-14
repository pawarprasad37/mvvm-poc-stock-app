package com.example.domain.usecase

import com.example.domain.model.Holding
import com.example.domain.repository.HoldingsRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for the [GetHoldingsUseCase].
 */
class GetHoldingsUseCaseTest {

    private lateinit var holdingsRepository: HoldingsRepository
    private lateinit var getHoldingsUseCase: GetHoldingsUseCase

    @Before
    fun setUp() {
        // Mock the repository dependency.
        holdingsRepository = mockk()
        getHoldingsUseCase = GetHoldingsUseCase(holdingsRepository)
    }

    @Test
    fun `use case should calculate portfolio data correctly on success`() = runTest {
        // Given: A list of sample holdings is defined.
        val holdings = listOf(
            // Profitable holding
            Holding(symbol = "S1", quantity = 10, ltp = 100.0, avgPrice = 80.0, close = 90.0),
            // Loss-making holding
            Holding(symbol = "S2", quantity = 5, ltp = 200.0, avgPrice = 210.0, close = 220.0)
        )
        // The repository is mocked to return the sample data.
        coEvery { holdingsRepository.getHoldings() } returns flowOf(Result.success(holdings))

        // When: The use case is invoked and the first result from the flow is collected.
        val result = getHoldingsUseCase().first()

        // Then: The result should be a success and the calculated data should be correct.
        assert(result.isSuccess)
        val portfolioData = result.getOrNull()
        assert(portfolioData != null)
        portfolioData!!

        // Expected values based on the formulas:
        // Current Value = (10 * 100.0) + (5 * 200.0) = 1000 + 1000 = 2000.0
        val expectedCurrentValue = 2000.0
        // Total Investment = (10 * 80.0) + (5 * 210.0) = 800 + 1050 = 1850.0
        val expectedTotalInvestment = 1850.0
        // Total P&L = 2000.0 - 1850.0 = 150.0
        val expectedTotalPandL = 150.0
        // Today's P&L = ((90.0 - 100.0) * 10) + ((220.0 - 200.0) * 5) = -100 + 100 = 0.0
        val expectedTodaysPandL = 0.0

        assertEquals(expectedCurrentValue, portfolioData.currentValue, 0.001)
        assertEquals(expectedTotalInvestment, portfolioData.totalInvestment, 0.001)
        assertEquals(expectedTotalPandL, portfolioData.totalPandL, 0.001)
        assertEquals(expectedTodaysPandL, portfolioData.todaysPandL, 0.001)

        // Check individual P&L calculations
        // S1 P&L = (100.0 - 80.0) * 10 = 200.0
        val expectedPnlS1 = 200.0
        // S2 P&L = (200.0 - 210.0) * 5 = -50.0
        val expectedPnlS2 = -50.0

        assertEquals(expectedPnlS1, portfolioData.holdings[0].profitAndLoss, 0.001)
        assertEquals(expectedPnlS2, portfolioData.holdings[1].profitAndLoss, 0.001)
    }

    @Test
    fun `use case should propagate failure from repository`() = runTest {
        // Given: The repository is mocked to return a failure.
        val exception = Exception("Network error")
        coEvery { holdingsRepository.getHoldings() } returns flowOf(Result.failure(exception))

        // When: The use case is invoked.
        val result = getHoldingsUseCase().first()

        // Then: The result should be a failure.
        assert(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }
}
