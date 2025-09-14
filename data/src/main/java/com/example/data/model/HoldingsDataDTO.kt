package com.example.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object for the nested "data" object in the API response.
 */
data class HoldingsDataDTO(
    @SerializedName("userHolding") val userHolding: List<HoldingDTO>?
)
