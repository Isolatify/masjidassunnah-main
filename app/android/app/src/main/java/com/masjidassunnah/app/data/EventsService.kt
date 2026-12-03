package com.masjidassunnah.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/**
 * Fetches the masjid's published events from the same Supabase table the
 * website reads, so the app and the site can never drift apart.
 */
object EventsService {
    const val SUPABASE_URL = "https://thhsnrnecsybbrskocwf.supabase.co"
    const val ANON_KEY =
        "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InRoaHNucm5lY3N5YmJyc2tvY3dmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODkxNzA1OTIsImV4cCI6MjEwNDc0NjU5Mn0.pC1CjR3tqSQ2-_uvJeKMvAE1c8qLFpxmBPDT5TEEFn4"

    private const val CACHE_NAME = "events"

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    fun cachedEvents(): List<EventDisplay>? {
        val stored = DiskCache.read<List<Event>>(CACHE_NAME) ?: return null
        return stored.map { EventDisplay.decorate(it) }
    }

    /** Serves the cached list immediately, then refreshes from Supabase. */
    suspend fun load(): LoadOutcome<List<EventDisplay>> = withContext(Dispatchers.IO) {
        val cached = cachedEvents()
        try {
            val events = fetch()
            DiskCache.write(events, CACHE_NAME)
            LoadOutcome.fresh(events.map { EventDisplay.decorate(it) })
        } catch (error: Throwable) {
            LoadOutcome.failed(cached, message(error))
        }
    }

    private fun fetch(): List<Event> {
        val url = "$SUPABASE_URL/rest/v1/events" +
            "?select=*&status=eq.published&order=date_start.desc"

        val body = Http.get(
            url,
            headers = mapOf(
                "apikey" to ANON_KEY,
                "Authorization" to "Bearer $ANON_KEY",
            ),
        )

        // PostgREST returns a bare JSON array; a wrapped object is tolerated too.
        val trimmed = body.trimStart()
        return if (trimmed.startsWith("[")) {
            json.decodeFromString<List<Event>>(body)
        } else {
            json.decodeFromString<Map<String, List<Event>>>(body)["events"]
                ?: throw IllegalStateException("Unexpected events payload")
        }
    }

    private fun message(error: Throwable): String = Http.message(
        error = error,
        offline = "You're offline. Showing the last saved events.",
        generic = "Couldn't reach the events service.",
        label = "Events service",
    )
}
