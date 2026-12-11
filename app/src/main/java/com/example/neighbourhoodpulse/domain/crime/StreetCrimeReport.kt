package com.example.neighbourhoodpulse.domain.crime

data class StreetCrimeReport(
    val postcode: String,
    val month: String,
    val incidents: List<StreetCrime>,
) {
    fun categoryBreakdown(): List<CrimeCategoryCount> =
        incidents.groupingBy { it.category?.takeUnless(String::isBlank) }
            .eachCount()
            .map { (category, count) -> CrimeCategoryCount(category, count, count.toDouble() / incidents.size) }
            .sortedWith(compareByDescending<CrimeCategoryCount> { it.count }.thenBy { it.category.orEmpty() })
}

data class StreetCrime(val category: String?)

data class CrimeCategoryCount(val category: String?, val count: Int, val share: Double)
