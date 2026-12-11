package com.example.neighbourhoodpulse.data.repository

import android.content.Context
import com.example.neighbourhoodpulse.domain.postcode.SavedPlacesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class SavedPlacesRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context,
) : SavedPlacesRepository {
    private val preferences by lazy { context.getSharedPreferences("saved_places", Context.MODE_PRIVATE) }
    private val lock = Mutex()

    override suspend fun savedPostcodes(): Set<String> = withContext(Dispatchers.IO) {
        lock.withLock { readPostcodes() }
    }

    override suspend fun setSaved(postcode: String, isSaved: Boolean): Set<String> = withContext(Dispatchers.IO) {
        lock.withLock {
            val current = readPostcodes()
            val updated = if (isSaved) current + postcode else current - postcode
            // Confirm the disk write before showing the change on the screen.
            if (!preferences.edit().putStringSet(POSTCODES, updated).commit()) {
                throw IOException("Could not write saved postcodes")
            }
            updated
        }
    }

    private fun readPostcodes(): Set<String> =
        preferences.getStringSet(POSTCODES, emptySet()).orEmpty().toSet()

    private companion object {
        const val POSTCODES = "postcodes"
    }
}
