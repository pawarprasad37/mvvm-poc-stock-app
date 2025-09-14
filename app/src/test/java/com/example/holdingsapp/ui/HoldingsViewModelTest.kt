package com.example.holdingsapp.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.domain.model.PortfolioData
import com.example.domain.usecase.GetHoldingsUseCase
import com.example.holdingsapp.util.MainCoroutineRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Unit tests for the [HoldingsViewModel].
 */
@ExperimentalCoroutinesApi
class HoldingsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private lateinit var getHoldingsUseCase: GetHoldingsUseCase
    private lateinit var viewModel: HoldingsViewModel

    @Before
    fun setUp() {
        // Mock the use case dependency before each test.
        getHoldingsUseCase = mockk()
    }

    @Test
    fun `when use case returns success, uiState should be Success`() = runTest {
        // Given: The use case is mocked to return a successful result.
        val mockData = PortfolioData(emptyList(), 0.0, 0.0, 0.0, 0.0)
        coEvery { getHoldingsUseCase() } returns flowOf(Result.success(mockData))

        // When: The ViewModel is initialized.
        viewModel = HoldingsViewModel(getHoldingsUseCase)

        // Then: The uiState should be updated to the Success state with the correct data.
        // The initial state is Loading, but the flow emission is immediate in the test,
        // so we can directly assert the final state.
        assertEquals(HoldingsUiState.Success(mockData), viewModel.uiState.value)
    }

    @Test
    fun `when use case returns failure, uiState should be Error`() = runTest {
        // Given: The use case is mocked to return a failure result.
        val errorMessage = "Test error"
        coEvery { getHoldingsUseCase() } returns flowOf(Result.failure(Exception(errorMessage)))

        // When: The ViewModel is initialized.
        viewModel = HoldingsViewModel(getHoldingsUseCase)

        // Then: The uiState should be updated to the Error state with the correct message.
        val expectedState = HoldingsUiState.Error(errorMessage)
        assertEquals(expectedState, viewModel.uiState.value)
    }
}
