package com.example.data.repository

import com.example.data.model.HoldingDTO
import com.example.data.model.HoldingsDataDTO
import com.example.data.model.HoldingsResponse
import com.example.data.remote.ApiService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

/**
 * Unit tests for the [HoldingsRepositoryImpl].
 */
class HoldingsRepositoryImplTest {

    private lateinit var apiService: ApiService
    private lateinit var repository: HoldingsRepositoryImpl

    @Before
    fun setUp() {
        apiService = mockk()
        repository = HoldingsRepositoryImpl(apiService)
    }

    @Test
    fun `when api call is successful, getHoldings should emit mapped domain models`() = runTest {
        // Given: The ApiService is mocked to return a successful response with DTOs.
        val dtoList = listOf(
            HoldingDTO("S1", 10, 100.0, 80.0, 90.0),
            // This DTO has a null symbol and should be filtered out by the mapper.
            HoldingDTO(null, 5, 200.0, 210.0, 220.0)
        )
        val responseDto = HoldingsResponse(HoldingsDataDTO(dtoList))
        val successResponse = Response.success(responseDto)
        coEvery { apiService.getHoldings() } returns successResponse

        // When: getHoldings is called.
        val result = repository.getHoldings().first()

        // Then: The result should be a success, containing a list of correctly mapped and
        // filtered domain models.
        assertTrue(result.isSuccess)
        val domainList = result.getOrNull()!!
        assertEquals(1, domainList.size)
        assertEquals("S1", domainList[0].symbol)
        assertEquals(10, domainList[0].quantity)
    }

    @Test
    fun `when api call is successful but body is null, getHoldings should emit empty list`() = runTest {
        // Given: The ApiService returns a successful response with a null body.
        val successResponse = Response.success<HoldingsResponse>(null)
        coEvery { apiService.getHoldings() } returns successResponse

        // When: getHoldings is called.
        val result = repository.getHoldings().first()

        // Then: The result should be a success with an empty list.
        assertTrue(result.isSuccess)
        val domainList = result.getOrNull()!!
        assertTrue(domainList.isEmpty())
    }

    @Test
    fun `when api call is not successful, getHoldings should emit failure`() = runTest {
        // Given: The ApiService returns an error response.
        val errorResponse = Response.error<HoldingsResponse>(404, "Not Found".toResponseBody(null))
        coEvery { apiService.getHoldings() } returns errorResponse

        // When: getHoldings is called.
        val result = repository.getHoldings().first()

        // Then: The result should be a failure.
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("404") ?: false)
    }

    @Test
    fun `when api call throws exception, getHoldings should emit failure`() = runTest {
        // Given: The ApiService is mocked to throw an exception.
        val exception = Exception("Network error")
        coEvery { apiService.getHoldings() } throws exception

        // When: getHoldings is called.
        val result = repository.getHoldings().first()

        // Then: The result should be a failure containing the original exception.
        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }
}
