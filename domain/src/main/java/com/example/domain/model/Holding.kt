package com.example.domain.model

/**
 * Domain model for a stock holding.
 */
data class Holding(
    val symbol: String,
    val quantity: Int,
    val ltp: Double,
    val avgPrice: Double,
    val close: Double
)
