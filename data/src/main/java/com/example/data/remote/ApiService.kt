package com.example.data.remote

import com.example.data.model.HoldingsResponse
import retrofit2.Response
import retrofit2.http.GET

/**
 * Retrofit service interface for the holdings API.
 */
interface ApiService {

    @GET("/")
    suspend fun getHoldings(): Response<HoldingsResponse>
}
