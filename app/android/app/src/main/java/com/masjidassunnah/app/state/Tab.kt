package com.masjidassunnah.app.state

/** The four tabs. Kept platform-neutral so any screen can switch to another. */
enum class Tab(val title: String) {
    HOME("Home"),
    PRAYER("Prayer"),
    EVENTS("Events"),
    SETTINGS("Settings"),
}
