package com.masjidassunnah.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/** One hadith, resolved for a specific Sydney day. */
@Serializable
data class Hadith(
    /** The Sydney `yyyy-MM-dd` this was chosen for. */
    val dayKey: String = "",
    /** `The Messenger of Allah (ﷺ) said:` */
    val attribution: String = "",
    /** The saying itself, with any leading narrator chain removed. */
    val text: String = "",
    /** `Sahih al-Bukhari 1234` */
    val citation: String = "",
    val collection: String = "",
    val number: Int = 0,
)

/**
 * Hadith of the Day.
 *
 * Uses `fawazahmed0/hadith-api`, which serves a **single** hadith per request at
 * `/editions/<collection>/<number>.json` — a payload of a few hundred bytes rather
 * than a whole collection. The collection and number are derived deterministically
 * from the Sydney date, so the same hadith shows all day and only changes on
 * rollover, and the choice is reproducible without storing anything.
 */
object HadithService {
    private const val BASE = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions"
    private const val CACHE_NAME = "hadith"

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    private val lock = Any()

    /** Bukhari carries thousands of entries, so daily rotation stays fresh for
     *  decades; Qudsi is the guaranteed non-empty fallback. */
    private class Collection(
        val slug: String,
        val citationName: String,
        val upperBound: Int,
    ) {
        fun url(number: Int) = "$BASE/$slug/$number.json"
    }

    private val primary = Collection("eng-bukhari", "Sahih al-Bukhari", 7563)
    private val fallback = Collection("eng-qudsi", "Forty Hadith Qudsi", 40)

    /** DJB2 over the date key: stable, well-distributed, and identical on iOS. */
    private fun hash(string: String): Long {
        var h = 5381L
        for (ch in string) h = h * 33 + ch.code.toLong()
        return h
    }

    /** Today's hadith: from cache when the date matches, otherwise fetched. */
    suspend fun todaysHadith(): Hadith? = withContext(Dispatchers.IO) {
        val dayKey = Sydney.todayKey

        cachedHadiths().firstOrNull { it.dayKey == dayKey }?.let { return@withContext it }

        val seed = hash(dayKey)
        val primaryNumber = 1 + (seed % primary.upperBound).toInt()
        val fallbackNumber = 1 + ((seed shr 16) % fallback.upperBound).toInt()

        fetch(primary, primaryNumber, dayKey)?.let { return@withContext store(it) }
        fetch(fallback, fallbackNumber, dayKey)?.let { return@withContext store(it) }
        cachedHadiths().firstOrNull()
    }

    // MARK: - Networking

    @Serializable
    private class Payload(val hadiths: List<Item> = emptyList()) {
        @Serializable
        class Item(
            val hadithnumber: Int? = null,
            val text: String? = null,
            @SerialName("book") val book: String? = null,
        )
    }

    private fun fetch(collection: Collection, number: Int, dayKey: String): Hadith? {
        val body = try {
            Http.get(collection.url(number))
        } catch (_: Throwable) {
            return null
        }

        val raw = try {
            json.decodeFromString<Payload>(body).hadiths.firstOrNull()?.text?.trim().orEmpty()
        } catch (_: Throwable) {
            return null
        }
        if (raw.isEmpty()) return null

        return Hadith(
            dayKey = dayKey,
            attribution = "The Messenger of Allah (ﷺ) said:",
            text = clean(raw),
            citation = "${collection.citationName} $number",
            collection = collection.slug,
            number = number,
        )
    }

    // MARK: - Text shaping

    /**
     * The source texts open with a narrator chain. The card already states who is
     * speaking, so the chain is lifted off the front — but only when an unambiguous
     * pattern matches, so nothing is ever mangled.
     */
    fun clean(input: String): String {
        var text = input.trim()
        if (text.isEmpty()) return input

        // "Narrated 'Umar bin Al-Khattab: …" → "…"
        Regex("^Narrated\\s+[^:]+:\\s*", RegexOption.DOT_MATCHES_ALL)
            .find(text)?.let { text = text.substring(it.range.last + 1) }

        // "On the authority of … (ﷺ) said: …" → "…"
        Regex("^On the authority of.*?\\(ﷺ\\)\\s*said:\\s*", RegexOption.DOT_MATCHES_ALL)
            .find(text)?.let { text = text.substring(it.range.last + 1) }

        // "… saying, \"…\"" → the quoted span, when it is clearly one quotation.
        Regex("\\bsaying,\\s*\"", RegexOption.DOT_MATCHES_ALL).find(text)?.let { marker ->
            val after = text.substring(marker.range.last + 1)
            val closing = after.lastIndexOf('"')
            if (closing > 0) {
                val quoted = after.substring(0, closing)
                if (quoted.trim().isNotEmpty()) text = quoted
            }
        }

        val trimmed = text.trim()
        return trimmed.ifEmpty { input }
    }

    // MARK: - Cache

    /** Keeps a rolling week so yesterday's hadith still resolves after a rollover. */
    fun cachedHadiths(): List<Hadith> =
        DiskCache.read<List<Hadith>>(CACHE_NAME)
            .orEmpty()
            .sortedByDescending { it.dayKey }

    private fun store(hadith: Hadith): Hadith = synchronized(lock) {
        val all = cachedHadiths().filter { it.dayKey != hadith.dayKey }.toMutableList()
        all.add(hadith)

        val cutoff = Sydney.keyOffset(Sydney.todayKey, -7) ?: hadith.dayKey
        val pruned = all.filter { it.dayKey >= cutoff }

        DiskCache.write(pruned, CACHE_NAME)
        hadith
    }
}
