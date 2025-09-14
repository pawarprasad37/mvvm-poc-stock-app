package com.example.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object for the top-level API response.
 */
data class HoldingsResponse(
    @SerializedName("data") val data: HoldingsDataDTO?
)
