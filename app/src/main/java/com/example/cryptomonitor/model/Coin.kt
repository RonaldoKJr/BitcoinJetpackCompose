package com.example.cryptomonitor.model

import com.squareup.moshi.Json

data class Coin(
    val id: String,
    val symbol: String,
    val name: String,
    @Json(name = "current_price") val current_price: Double,
    @Json(name = "market_cap") val market_cap: Double,
    @Json(name = "image") val image: String?,
    // not provided by API, used locally
    val isFavorite: Boolean = false
)
