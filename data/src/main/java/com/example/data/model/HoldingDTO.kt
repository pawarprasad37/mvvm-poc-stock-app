package com.example.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object for a single stock holding from the API.
 */
data class HoldingDTO(
    @SerializedName("symbol") val symbol: String?,
    @SerializedName("quantity") val quantity: Int?,
    @SerializedName("ltp") val ltp: Double?,
    @SerializedName("avgPrice") val avgPrice: Double?,
    @SerializedName("close") val close: Double?
)
