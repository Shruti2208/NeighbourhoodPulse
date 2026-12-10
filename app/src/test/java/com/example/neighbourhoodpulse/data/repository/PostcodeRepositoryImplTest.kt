package com.example.neighbourhoodpulse.data.repository

import com.example.neighbourhoodpulse.data.remote.PostcodesApi
import com.example.neighbourhoodpulse.domain.postcode.PostcodeLookupError
import com.example.neighbourhoodpulse.domain.postcode.PostcodeLookupResult
import com.example.neighbourhoodpulse.domain.postcode.ResolvedPostcode
import java.io.IOException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class PostcodeRepositoryImplTest {
    @Test
    fun normalizesTheRequestAndKeepsTheApiPostcodeAndLocation() = runTest {
        val repository = repository {
            assertEquals("/postcodes/SW1A1AA", it.request().url.encodedPath)
            response(
                it,
                200,
                """
                {
                  "status": 200,
                  "result": {
                    "postcode": "SW1A 1AA",
                    "latitude": 51.50101,
                    "longitude": -0.141563,
                    "country": "England",
                    "region": "London",
                    "admin_district": "Westminster",
                    "quality": 1
                  }
                }
                """.trimIndent(),
            )
        }

        assertEquals(
            PostcodeLookupResult.Success(
                ResolvedPostcode("SW1A 1AA", 51.50101, -0.141563, "England", "London", "Westminster"),
            ),
            repository.lookup(" sw1a  1aa "),
        )
    }

    @Test
    fun distinguishesAnUnknownPostcodeFromRateLimitsAndServerErrors() = runTest {
        val cases = mapOf(
            404 to PostcodeLookupError.NOT_FOUND,
            429 to PostcodeLookupError.TEMPORARY,
            503 to PostcodeLookupError.TEMPORARY,
        )

        for ((code, expected) in cases) {
            val repository = repository { response(it, code, """{"status":$code}""") }
            assertEquals(PostcodeLookupResult.Failure(expected), repository.lookup("ZZ99ZZ"))
        }
    }

    @Test
    fun distinguishesMissingCoordinatesFromInvalidResponseData() = runTest {
        val missingCoordinates = repository {
            response(it, 200, """{"result":{"postcode":"SW1A 1AA","latitude":null}}""")
        }
        val missingResult = repository { response(it, 200, """{"result":null}""") }
        val malformedJson = repository { response(it, 200, "{") }

        assertEquals(
            PostcodeLookupResult.Failure(PostcodeLookupError.COORDINATES_UNAVAILABLE),
            missingCoordinates.lookup("SW1A 1AA"),
        )
        for (repository in listOf(missingResult, malformedJson)) {
            assertEquals(
                PostcodeLookupResult.Failure(PostcodeLookupError.INVALID_RESPONSE),
                repository.lookup("SW1A 1AA"),
            )
        }
    }

    @Test
    fun treatsConnectionFailureAsRetryable() = runTest {
        val repository = repository { throw IOException("Simulated connection failure") }

        assertEquals(
            PostcodeLookupResult.Failure(PostcodeLookupError.TEMPORARY),
            repository.lookup("SW1A 1AA"),
        )
    }

    private fun repository(interceptor: Interceptor): PostcodeRepositoryImpl {
        val api = Retrofit.Builder()
            .baseUrl("https://postcodes.example/")
            .client(OkHttpClient.Builder().addInterceptor(interceptor).build())
            .addConverterFactory(JsonFormat.asConverterFactory(JSON))
            .build()
            .create(PostcodesApi::class.java)
        return PostcodeRepositoryImpl(api)
    }

    private fun response(chain: Interceptor.Chain, code: Int, json: String): Response =
        Response.Builder()
            .request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("Test response")
            .body(json.toResponseBody(JSON))
            .build()

    private companion object {
        val JSON = "application/json".toMediaType()
        val JsonFormat = Json { ignoreUnknownKeys = true }
    }
}
