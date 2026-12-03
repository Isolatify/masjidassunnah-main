package com.masjidassunnah.app.data

import java.io.IOException
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

/**
 * The result of a load: [value] is what the UI should already be showing,
 * [refreshed] is whether a network refresh succeeded, [error] explains a failure
 * that still has cached data behind it.
 */
data class LoadOutcome<Value>(
    val value: Value? = null,
    val refreshed: Boolean = false,
    val error: String? = null,
) {
    companion object {
        fun <Value> cached(value: Value?): LoadOutcome<Value> =
            LoadOutcome(value = value, refreshed = false, error = null)

        fun <Value> fresh(value: Value): LoadOutcome<Value> =
            LoadOutcome(value = value, refreshed = true, error = null)

        fun <Value> failed(value: Value?, error: String): LoadOutcome<Value> =
            LoadOutcome(value = value, refreshed = false, error = error)
    }
}

/** Raised for non-2xx responses, carrying the status the message needs. */
class HttpStatusException(val status: Int) : IOException("Service returned $status")

/**
 * Blocking `HttpURLConnection` GET. Kept deliberately dependency-free: the app
 * only ever makes three simple calls, all of them off the main thread.
 */
object Http {
    private const val CONNECT_TIMEOUT_MS = 20_000
    private const val READ_TIMEOUT_MS = 40_000

    fun get(url: String, headers: Map<String, String> = emptyMap()): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = CONNECT_TIMEOUT_MS
        connection.readTimeout = READ_TIMEOUT_MS
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("Accept", "application/json")
        for ((key, value) in headers) {
            connection.setRequestProperty(key, value)
        }

        try {
            val status = connection.responseCode
            if (status !in 200..299) throw HttpStatusException(status)
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    /**
     * Turns a failure into a sentence a person can act on. Offline is called out
     * explicitly, because the app still has cached data to show behind it.
     */
    fun message(error: Throwable, offline: String, generic: String, label: String = "The service"): String {
        var cause: Throwable? = error
        while (cause != null) {
            when (cause) {
                is UnknownHostException, is SocketTimeoutException, is ConnectException ->
                    return offline
                is HttpStatusException ->
                    return "$label returned ${cause.status}."
            }
            cause = cause.cause
        }
        return generic
    }
}
