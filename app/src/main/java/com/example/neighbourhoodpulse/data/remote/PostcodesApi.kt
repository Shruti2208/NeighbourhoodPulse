package com.example.neighbourhoodpulse.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface PostcodesApi {
    // Return the HTTP response so the repository can distinguish a 404 from a server error.
    @GET("postcodes/{postcode}")
    suspend fun lookup(@Path("postcode") postcode: String): Response<PostcodeResponseDto>
}

// Postcodes.io wraps the location fields inside "result".
@Serializable
data class PostcodeResponseDto(val result: PostcodeDto? = null)

@Serializable
data class PostcodeDto(
    val postcode: String,
    // Defaults let the repository handle omitted coordinates the same way as explicit nulls.
    val latitude: Double? = null,
    val longitude: Double? = null,
    val country: String? = null,
    val region: String? = null,
    @SerialName("admin_district") val adminDistrict: String? = null,
)
