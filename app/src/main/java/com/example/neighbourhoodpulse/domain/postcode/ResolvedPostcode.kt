package com.example.neighbourhoodpulse.domain.postcode

data class ResolvedPostcode(
    val postcode: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    val region: String? = null,
    val adminDistrict: String? = null,
)
