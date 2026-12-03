package com.masjidassunnah.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent

/**
 * The app's single outbound affordance.
 *
 * Register and Donate are the only two controls that ever leave the app, and
 * both open in a Chrome Custom Tab — the Android counterpart of
 * `SFSafariViewController`. Falls back to the system browser when no Custom
 * Tabs provider is installed.
 */
object Browser {
    fun open(context: Context, url: String) {
        if (url.isBlank()) return
        val uri = Uri.parse(url) ?: return

        try {
            val customTabs = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
            customTabs.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            customTabs.launchUrl(context, uri)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            } catch (_: Exception) {
                // Nothing can open this URL — silently ignore rather than crash
                // a tap on a button the user was told would work.
            }
        }
    }
}
