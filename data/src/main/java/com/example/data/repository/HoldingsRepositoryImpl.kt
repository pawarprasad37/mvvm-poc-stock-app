package com.example.data.repository

import com.example.data.mapper.toDomain
import com.example.data.remote.ApiService
import com.example.domain.model.Holding
import com.example.domain.repository.HoldingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/**
 * Concrete implementation of the `HoldingsRepository`.
 */
class HoldingsRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : HoldingsRepository {

    override fun getHoldings(): Flow<Result<List<Holding>>> = flow {
        try {
            val response = apiService.getHoldings()
            if (response.isSuccessful) {
                val holdings = response.body()?.data?.userHolding?.mapNotNull { it.toDomain() } ?: emptyList()
                emit(Result.success(holdings))
            } else {
                emit(Result.failure(Exception("API Error: ${response.code()} ${response.message()}")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)
}
