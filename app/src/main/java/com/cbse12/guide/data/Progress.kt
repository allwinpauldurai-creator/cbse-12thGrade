package com.cbse12.guide.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Chapters the student has marked as studied, kept on the device. Keys are "subject/chapter". */
class Progress(context: Context) {

    private val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)
    private val _studied = MutableStateFlow(prefs.getStringSet(KEY, emptySet())!!.toSet())
    val studied: StateFlow<Set<String>> = _studied.asStateFlow()

    fun isStudied(subject: String, chapter: String) = "$subject/$chapter" in _studied.value

    fun setStudied(subject: String, chapter: String, done: Boolean) {
        val key = "$subject/$chapter"
        val next = if (done) _studied.value + key else _studied.value - key
        _studied.value = next
        prefs.edit { putStringSet(KEY, next) }
    }

    fun countFor(subject: String, studied: Set<String>) = studied.count { it.startsWith("$subject/") }

    private companion object {
        const val KEY = "studied"
    }
}
