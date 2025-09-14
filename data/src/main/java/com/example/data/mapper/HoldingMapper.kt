package com.example.data.mapper

import com.example.data.model.HoldingDTO
import com.example.domain.model.Holding

/**
 * Mapper function to convert a `HoldingDTO` (Data Transfer Object) to a `Holding` domain model.
 */
fun HoldingDTO.toDomain(): Holding? {
    // This is a defensive check to ensure the data from the API is valid before creating
    // a domain object. If any critical piece of information is missing, we treat the
    // record as invalid by returning null.
    return if (symbol != null && quantity != null && ltp != null && avgPrice != null && close != null) {
        Holding(
            symbol = symbol,
            quantity = quantity,
            ltp = ltp,
            avgPrice = avgPrice,
            close = close
        )
    } else {
        null
    }
}
