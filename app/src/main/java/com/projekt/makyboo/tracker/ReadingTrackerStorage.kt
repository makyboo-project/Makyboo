package com.projekt.makyboo.tracker

import android.content.Context
import java.time.LocalDate

class ReadingTrackerStorage(context: Context) {

    private val prefs = context.getSharedPreferences("reading_tracker_prefs", Context.MODE_PRIVATE)

    private fun keyForBook(bookId: Int) = "book_days_$bookId"

    fun getReadDays(bookId: Int): Set<LocalDate> {
        val raw = prefs.getStringSet(keyForBook(bookId), emptySet()) ?: emptySet()
        return raw.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.toSet()
    }

    fun toggleDay(bookId: Int, date: LocalDate): Set<LocalDate> {
        val current = getReadDays(bookId).toMutableSet()
        if (current.contains(date)) {
            current.remove(date)
        } else {
            current.add(date)
        }
        prefs.edit()
            .putStringSet(keyForBook(bookId), current.map { it.toString() }.toSet())
            .apply()
        return current
    }
}