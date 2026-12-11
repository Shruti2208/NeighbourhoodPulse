package com.example.neighbourhoodpulse.domain.crime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StreetCrimeReportTest {
    @Test
    fun breakdownSortsByCountAndIncludesRecordsWithNoCategory() {
        val report = StreetCrimeReport(
            postcode = "SW1A 1AA",
            month = "2026-10",
            incidents = listOf(
                StreetCrime("burglary"),
                StreetCrime(null),
                StreetCrime("shoplifting"),
                StreetCrime("shoplifting"),
                StreetCrime("  "),
                StreetCrime("shoplifting"),
            ),
        )

        assertEquals(
            listOf(
                CrimeCategoryCount("shoplifting", 3, 3.0 / 6),
                CrimeCategoryCount(null, 2, 2.0 / 6),
                CrimeCategoryCount("burglary", 1, 1.0 / 6),
            ),
            report.categoryBreakdown(),
        )
    }

    @Test
    fun emptyReportHasNoCategoryBars() {
        val report = StreetCrimeReport("SW1A 1AA", "2026-10", emptyList())

        assertTrue(report.categoryBreakdown().isEmpty())
    }
}
