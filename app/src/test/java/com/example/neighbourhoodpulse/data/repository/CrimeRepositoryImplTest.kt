package com.example.neighbourhoodpulse.data.repository

import com.example.neighbourhoodpulse.data.remote.PoliceApi
import com.example.neighbourhoodpulse.domain.crime.StreetCrime
import com.example.neighbourhoodpulse.domain.crime.StreetCrimeReport
import com.example.neighbourhoodpulse.domain.postcode.ResolvedPostcode
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class CrimeRepositoryImplTest {
    @Test
    fun picksTheNewestUsableMonthFromAnUnsortedResponse() = runTest {
        val repository = repository(
            """
            [
              {"date": "2025-12", "stop-and-search": ["metropolitan"]},
              {"date": "2026-13"},
              {"date": "2026-01"},
              {},
              {"date": "2024-07"}
            ]
            """.trimIndent(),
        )

        assertEquals("2026-01", repository.latestAvailableMonth())
    }

    @Test
    fun returnsNullWhenNoMonthIsAvailable() = runTest {
        assertNull(repository("[]").latestAvailableMonth())
    }

    @Test
    fun availableMonthsAreUniqueAndSortedNewestFirst() = runTest {
        val repository = repository(
            """[{"date":"2025-12"},{"date":"2026-01"},{"date":"2026-01"},{"date":"2026-13"},{}]""",
        )

        assertEquals(listOf("2026-01", "2025-12"), repository.availableMonths())
    }

    @Test
    fun surfacesAServiceFailureSeparatelyFromAnEmptyList() = runTest {
        val repository = repository("{}", statusCode = 503)
        val failure = runCatching { repository.latestAvailableMonth() }.exceptionOrNull()

        assertEquals(503, (failure as? HttpException)?.code())
    }

    @Test
    fun sendsThePostcodeCoordinatesAndNewestMonth() = runTest {
        val repository = repository { chain ->
            val request = chain.request()
            when (request.url.encodedPath) {
                "/api/crimes-street-dates" -> response(request, AVAILABLE_MONTHS)
                "/api/crimes-street/all-crime" -> {
                    assertEquals("52.629729", request.url.queryParameter("lat"))
                    assertEquals("-1.131592", request.url.queryParameter("lng"))
                    assertEquals("2026-01", request.url.queryParameter("date"))
                    response(
                        request,
                        """[{"category":"bicycle-theft","month":"2026-01"},{"location":null}]""",
                    )
                }
                else -> error("Unexpected request path: ${request.url.encodedPath}")
            }
        }

        assertEquals(
            StreetCrimeReport(
                postcode = LOCATION.postcode,
                month = "2026-01",
                incidents = listOf(StreetCrime("bicycle-theft"), StreetCrime(null)),
            ),
            repository.latestStreetCrimes(LOCATION),
        )
    }

    @Test
    fun skipsTheStreetCrimeRequestWhenThereIsNoMonth() = runTest {
        assertNull(repository("[]").latestStreetCrimes(LOCATION))
    }

    @Test
    fun returnsAnEmptyReportWhenTheApiReturnsNoIncidents() = runTest {
        assertEquals(
            StreetCrimeReport(LOCATION.postcode, "2026-01", emptyList()),
            streetCrimeRepository("[]").latestStreetCrimes(LOCATION),
        )
    }

    @Test
    fun surfacesAStreetCrimeHttpErrorSeparatelyFromAnEmptyReport() = runTest {
        val repository = streetCrimeRepository("{}", statusCode = 429)
        val failure = runCatching { repository.latestStreetCrimes(LOCATION) }.exceptionOrNull()

        assertEquals(429, (failure as? HttpException)?.code())
    }

    private fun streetCrimeRepository(json: String, statusCode: Int = 200): CrimeRepositoryImpl =
        repository { chain ->
            val request = chain.request()
            when (request.url.encodedPath) {
                "/api/crimes-street-dates" -> response(request, AVAILABLE_MONTHS)
                "/api/crimes-street/all-crime" -> response(request, json, statusCode)
                else -> error("Unexpected request path: ${request.url.encodedPath}")
            }
        }

    private fun repository(json: String, statusCode: Int = 200): CrimeRepositoryImpl =
        repository { chain ->
            val request = chain.request()
            assertEquals("/api/crimes-street-dates", request.url.encodedPath)
            response(request, json, statusCode)
        }

    private fun repository(interceptor: Interceptor): CrimeRepositoryImpl {
        val api = Retrofit.Builder()
            .baseUrl("https://police.example/api/")
            .client(OkHttpClient.Builder().addInterceptor(interceptor).build())
            .addConverterFactory(JsonFormat.asConverterFactory(JSON))
            .build()
            .create(PoliceApi::class.java)
        return CrimeRepositoryImpl(api)
    }

    private fun response(request: Request, json: String, statusCode: Int = 200): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(statusCode)
            .message("Test response")
            .body(json.toResponseBody(JSON))
            .build()

    private companion object {
        const val AVAILABLE_MONTHS = """[{"date":"2025-12"},{"date":"2026-01"}]"""
        val LOCATION = ResolvedPostcode("LE1 5YA", 52.629729, -1.131592)
        val JSON = "application/json".toMediaType()
        val JsonFormat = Json { ignoreUnknownKeys = true }
    }
}
