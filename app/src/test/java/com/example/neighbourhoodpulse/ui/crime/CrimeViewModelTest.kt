package com.example.neighbourhoodpulse.ui.crime

import com.example.neighbourhoodpulse.domain.crime.CrimeRepository
import com.example.neighbourhoodpulse.domain.crime.StreetCrime
import com.example.neighbourhoodpulse.domain.crime.StreetCrimeReport
import com.example.neighbourhoodpulse.domain.postcode.ResolvedPostcode
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.SerializationException
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CrimeViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsAReportForTheResolvedPostcodeAndIgnoresDuplicateDelivery() = runTest {
        val pending = CompletableDeferred<StreetCrimeReport>()
        val repository = TestCrimeRepository { _, _ -> pending.await() }
        val viewModel = CrimeViewModel(repository)

        assertEquals(CrimeUiState(), viewModel.uiState.value)
        viewModel.onPostcodeResolved(LONDON)
        assertEquals(CrimeUiState(LONDON, CrimeLookupStatus.Loading), viewModel.uiState.value)
        runCurrent()
        viewModel.onPostcodeResolved(LONDON)
        val report = StreetCrimeReport(LONDON.postcode, "2026-10", listOf(StreetCrime("bicycle-theft")))
        pending.complete(report)
        advanceUntilIdle()

        assertEquals(
            CrimeUiState(LONDON, CrimeLookupStatus.Loaded(report), MONTHS, "2026-10"),
            viewModel.uiState.value,
        )
        assertEquals(1, repository.monthLookups)
        assertEquals(listOf(LONDON to "2026-10"), repository.crimeLookups)
    }

    @Test
    fun reopeningTheSamePostcodeAfterResetLoadsTheLatestMonth() = runTest {
        val repository = TestCrimeRepository()
        val viewModel = CrimeViewModel(repository)
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()
        viewModel.selectMonth("2026-09")
        advanceUntilIdle()

        viewModel.resetLookup()
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()

        assertEquals("2026-10", viewModel.uiState.value.selectedMonth)
        assertEquals(2, repository.monthLookups)
        assertEquals(
            listOf(LONDON to "2026-10", LONDON to "2026-09", LONDON to "2026-10"),
            repository.crimeLookups,
        )
    }

    @Test
    fun trendShowsTheSixLatestPublishedMonthsInOrderAndReusesTheCurrentReport() = runTest {
        val months = listOf("2026-10", "2026-09", "2026-08", "2026-07", "2026-06", "2026-05", "2026-04")
        val repository = TestCrimeRepository(months = months) { location, month ->
            StreetCrimeReport(location.postcode, month, List(months.indexOf(month)) { StreetCrime("bicycle-theft") })
        }
        val viewModel = CrimeViewModel(repository)
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()
        assertEquals(listOf(LONDON to "2026-10"), repository.crimeLookups)

        viewModel.loadTrend()
        viewModel.loadTrend()
        advanceUntilIdle()

        val oldestFirst = months.take(6).reversed()
        assertEquals(
            CrimeTrendState.Loaded(oldestFirst.map { CrimeTrendMonth(it, months.indexOf(it)) }),
            viewModel.uiState.value.trend,
        )
        assertEquals(listOf(LONDON to "2026-10") + oldestFirst.dropLast(1).map { LONDON to it }, repository.crimeLookups)
        assertEquals("2026-10", viewModel.uiState.value.selectedMonth)
    }

    @Test
    fun trendKeepsZeroSeparateFromUnavailableAndRetriesOnlyMissingMonths() = runTest {
        var septemberAttempts = 0
        val repository = TestCrimeRepository { location, month ->
            if (month == "2026-09" && ++septemberAttempts == 1) throw IOException("Simulated network failure")
            StreetCrimeReport(location.postcode, month, emptyList())
        }
        val viewModel = CrimeViewModel(repository)
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()
        viewModel.loadTrend()
        advanceUntilIdle()
        assertEquals(
            CrimeTrendState.Loaded(
                listOf(CrimeTrendMonth("2026-08", 0), CrimeTrendMonth("2026-09", null), CrimeTrendMonth("2026-10", 0)),
            ),
            viewModel.uiState.value.trend,
        )

        viewModel.loadTrend()
        advanceUntilIdle()

        assertEquals(CrimeTrendState.Loaded(MONTHS.reversed().map { CrimeTrendMonth(it, 0) }), viewModel.uiState.value.trend)
        assertEquals(
            listOf("2026-10", "2026-08", "2026-09", "2026-09"),
            repository.crimeLookups.map { it.second },
        )
    }

    @Test
    fun trendSurvivesMonthSelectionAndCannotUpdateTheNextPostcode() = runTest {
        val londonAugust = CompletableDeferred<Unit>()
        val londonSeptember = CompletableDeferred<Unit>()
        val repository = TestCrimeRepository { location, month ->
            if (location == LONDON && month == "2026-08") londonAugust.await()
            if (location == LONDON && month == "2026-09") londonSeptember.await()
            StreetCrimeReport(location.postcode, month, emptyList())
        }
        val viewModel = CrimeViewModel(repository)
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()
        viewModel.loadTrend()
        runCurrent()
        viewModel.selectMonth("2026-09")
        londonAugust.complete(Unit)
        londonSeptember.complete(Unit)
        advanceUntilIdle()
        assertEquals(CrimeTrendState.Loaded(MONTHS.reversed().map { CrimeTrendMonth(it, 0) }), viewModel.uiState.value.trend)
        assertEquals("2026-09", viewModel.uiState.value.selectedMonth)

        viewModel.resetLookup()
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()
        viewModel.loadTrend()
        viewModel.onPostcodeResolved(LEICESTER)
        advanceUntilIdle()

        assertEquals(LEICESTER, viewModel.uiState.value.location)
        assertEquals(CrimeTrendState.Idle, viewModel.uiState.value.trend)
    }

    @Test
    fun retryUsesTheOriginalLocationAndReportingMonth() = runTest {
        var septemberAttempts = 0
        val repository = TestCrimeRepository { location, month ->
            if (month == "2026-09" && ++septemberAttempts == 1) throw IOException("Simulated network failure")
            StreetCrimeReport(location.postcode, month, emptyList())
        }
        val viewModel = CrimeViewModel(repository)
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()
        viewModel.selectMonth("2026-09")
        advanceUntilIdle()

        assertEquals(CrimeLookupStatus.Failed(isTemporary = true), viewModel.uiState.value.status)
        assertEquals("2026-09", viewModel.uiState.value.selectedMonth)
        viewModel.retryLookup()
        advanceUntilIdle()

        val report = StreetCrimeReport(LONDON.postcode, "2026-09", emptyList())
        assertEquals(CrimeLookupStatus.Loaded(report), viewModel.uiState.value.status)
        assertEquals(1, repository.monthLookups)
        assertEquals(listOf(LONDON to "2026-10", LONDON to "2026-09", LONDON to "2026-09"), repository.crimeLookups)
    }

    @Test
    fun tryAgainCanRepeatAnUnexpectedResponseAndIgnoresTapsWhileLoading() = runTest {
        var attempts = 0
        val repository = TestCrimeRepository { location, month ->
            if (++attempts == 1) throw SerializationException("Simulated unreadable response")
            StreetCrimeReport(location.postcode, month, emptyList())
        }
        val viewModel = CrimeViewModel(repository)
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()

        assertEquals(CrimeLookupStatus.Failed(isTemporary = false), viewModel.uiState.value.status)
        viewModel.retryLookup()
        assertEquals(CrimeLookupStatus.Loading, viewModel.uiState.value.status)
        viewModel.retryLookup()
        advanceUntilIdle()

        val report = StreetCrimeReport(LONDON.postcode, "2026-10", emptyList())
        assertEquals(CrimeLookupStatus.Loaded(report), viewModel.uiState.value.status)
        assertEquals(listOf(LONDON to "2026-10", LONDON to "2026-10"), repository.crimeLookups)
    }

    @Test
    fun leavingTheErrorAllowsAFreshSearchForTheSamePostcode() = runTest {
        var attempts = 0
        val repository = TestCrimeRepository { location, month ->
            if (++attempts == 1) throw IOException("Simulated network failure")
            StreetCrimeReport(location.postcode, month, emptyList())
        }
        val viewModel = CrimeViewModel(repository)
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()

        viewModel.dismissFailure()
        assertEquals(CrimeUiState(), viewModel.uiState.value)
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()

        val report = StreetCrimeReport(LONDON.postcode, "2026-10", emptyList())
        assertEquals(CrimeLookupStatus.Loaded(report), viewModel.uiState.value.status)
        assertEquals(2, repository.monthLookups)
    }

    @Test
    fun selectingAMonthLoadsItsRecordsAndCategoryBreakdownForTheSamePostcode() = runTest {
        val repository = TestCrimeRepository { location, month ->
            val records = if (month == "2026-09") {
                listOf(StreetCrime("burglary"), StreetCrime("shoplifting"))
            } else {
                listOf(StreetCrime("bicycle-theft"))
            }
            StreetCrimeReport(location.postcode, month, records)
        }
        val viewModel = CrimeViewModel(repository)
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()
        viewModel.openCategoryDetails("bicycle-theft")

        viewModel.selectMonth("2099-01")
        viewModel.selectMonth("2026-10")
        viewModel.selectMonth("2026-09")
        assertEquals(MONTHS, viewModel.uiState.value.availableMonths)
        assertEquals("2026-09", viewModel.uiState.value.selectedMonth)
        assertNull(viewModel.uiState.value.selectedCategory)
        assertEquals(CrimeLookupStatus.Loading, viewModel.uiState.value.status)
        advanceUntilIdle()

        val report = (viewModel.uiState.value.status as CrimeLookupStatus.Loaded).report
        assertEquals(LONDON.postcode, report.postcode)
        assertEquals("2026-09", report.month)
        assertEquals(2, report.incidents.size)
        assertEquals(listOf("burglary", "shoplifting"), report.categoryBreakdown().map { it.category })
        assertEquals(1, repository.monthLookups)
        assertEquals(listOf(LONDON to "2026-10", LONDON to "2026-09"), repository.crimeLookups)
    }

    @Test
    fun opensCategoryDetailsAndReturnsToTheSameReportWithoutFetchingAgain() = runTest {
        val repository = TestCrimeRepository { location, month ->
            StreetCrimeReport(
                location.postcode,
                month,
                listOf(StreetCrime("burglary"), StreetCrime("burglary"), StreetCrime(null)),
            )
        }
        val viewModel = CrimeViewModel(repository)
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()
        val results = viewModel.uiState.value

        viewModel.openCategoryDetails("shoplifting")
        assertNull(viewModel.uiState.value.selectedCategory)
        viewModel.openCategoryDetails("burglary")
        assertEquals(2, viewModel.uiState.value.selectedCategory?.count)
        viewModel.backToResults()
        assertEquals(results, viewModel.uiState.value)

        viewModel.openCategoryDetails(null)
        assertEquals(1, viewModel.uiState.value.selectedCategory?.count)
        assertEquals(1, repository.crimeLookups.size)
    }

    @Test
    fun aNewMonthCancelsThePreviousRequest() = runTest {
        val cancelled = CompletableDeferred<Unit>()
        val repository = TestCrimeRepository { location, month ->
            if (month == "2026-09") {
                try {
                    awaitCancellation()
                } finally {
                    cancelled.complete(Unit)
                }
            }
            StreetCrimeReport(location.postcode, month, emptyList())
        }
        val viewModel = CrimeViewModel(repository)
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()
        viewModel.selectMonth("2026-09")
        runCurrent()
        viewModel.selectMonth("2026-08")
        advanceUntilIdle()

        assertTrue(cancelled.isCompleted)
        val state = viewModel.uiState.value
        assertEquals("2026-08", state.selectedMonth)
        val report = StreetCrimeReport(LONDON.postcode, "2026-08", emptyList())
        assertEquals(CrimeLookupStatus.Loaded(report), state.status)
    }

    @Test
    fun aNewPostcodeCancelsThePreviousCrimeRequest() = runTest {
        val firstRequestCancelled = CompletableDeferred<Unit>()
        val repository = TestCrimeRepository { location, month ->
            if (location == LONDON) {
                try {
                    awaitCancellation()
                } finally {
                    firstRequestCancelled.complete(Unit)
                }
            }
            StreetCrimeReport(location.postcode, month, emptyList())
        }
        val viewModel = CrimeViewModel(repository)
        viewModel.onPostcodeResolved(LONDON)
        runCurrent()
        viewModel.onPostcodeResolved(LEICESTER)
        advanceUntilIdle()

        assertTrue(firstRequestCancelled.isCompleted)
        val report = StreetCrimeReport(LEICESTER.postcode, "2026-10", emptyList())
        assertEquals(
            CrimeUiState(LEICESTER, CrimeLookupStatus.Loaded(report), MONTHS, "2026-10"),
            viewModel.uiState.value,
        )
    }

    @Test
    fun showsTheCoverageMessageForScotlandWithoutCallingThePoliceApi() = runTest {
        val repository = TestCrimeRepository()
        val viewModel = CrimeViewModel(repository)
        val edinburgh = ResolvedPostcode("EH1 1YZ", 55.95, -3.19, country = "Scotland")
        viewModel.onPostcodeResolved(edinburgh)
        advanceUntilIdle()

        assertEquals(CrimeUiState(edinburgh, CrimeLookupStatus.UnsupportedLocation), viewModel.uiState.value)
        assertEquals(0, repository.monthLookups)
        assertTrue(repository.crimeLookups.isEmpty())
    }

    @Test
    fun showsWhenNoReportingMonthIsAvailable() = runTest {
        val repository = TestCrimeRepository(months = emptyList())
        val viewModel = CrimeViewModel(repository)
        viewModel.onPostcodeResolved(LONDON)
        advanceUntilIdle()

        assertEquals(CrimeUiState(LONDON, CrimeLookupStatus.NoReportingMonth), viewModel.uiState.value)
        assertTrue(repository.crimeLookups.isEmpty())
    }

    private class TestCrimeRepository(
        private val months: List<String> = MONTHS,
        private val loadReport: suspend (ResolvedPostcode, String) -> StreetCrimeReport = { location, date ->
            StreetCrimeReport(location.postcode, date, emptyList())
        },
    ) : CrimeRepository {
        var monthLookups = 0
            private set
        val crimeLookups = mutableListOf<Pair<ResolvedPostcode, String>>()

        override suspend fun availableMonths(): List<String> {
            monthLookups++
            return months
        }

        override suspend fun streetCrimes(location: ResolvedPostcode, month: String): StreetCrimeReport {
            crimeLookups += location to month
            return loadReport(location, month)
        }
    }

    private companion object {
        val MONTHS = listOf("2026-10", "2026-09", "2026-08")
        val LONDON = ResolvedPostcode("SW1A 1AA", 51.50101, -0.141563, country = "England")
        val LEICESTER = ResolvedPostcode("LE1 5YA", 52.629729, -1.131592, country = "England")
    }
}
