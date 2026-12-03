package com.masjidassunnah.app.data

import android.content.Context
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Tiny JSON-on-disk cache. Both platforms keep the last good payload so the app
 * can render instantly offline and survive a cold start without a network round trip.
 */
object DiskCache {
    @PublishedApi
    internal val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
        encodeDefaults = true
    }

    @PublishedApi
    internal var directory: File? = null
        private set

    @PublishedApi
    internal val lock = Any()

    fun init(context: Context) {
        synchronized(lock) {
            if (directory == null) {
                val dir = File(context.filesDir, "MasjidAsSunnah")
                if (!dir.exists()) dir.mkdirs()
                directory = dir
            }
        }
    }

    @PublishedApi
    internal fun target(name: String): File? {
        val dir = directory ?: return null
        return File(dir, "$name.json")
    }

    inline fun <reified T> write(value: T, name: String) {
        val file = target(name) ?: return
        val text = try {
            json.encodeToString(value)
        } catch (_: Exception) {
            return
        }
        synchronized(lock) {
            try {
                file.writeText(text)
            } catch (_: Exception) {
                // A full or read-only disk must never take the app down.
            }
        }
    }

    inline fun <reified T> read(name: String): T? {
        val file = target(name) ?: return null
        return try {
            if (!file.exists()) null
            else json.decodeFromString<T>(file.readText())
        } catch (_: Exception) {
            null
        }
    }

    fun remove(name: String) {
        val file = target(name) ?: return
        synchronized(lock) {
            try {
                file.delete()
            } catch (_: Exception) {
                // Nothing to do.
            }
        }
    }
}
