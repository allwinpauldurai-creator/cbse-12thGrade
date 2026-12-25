package com.cbse12.guide.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

/** Reads the bundled content from assets. Everything is offline. */
class ContentRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val subjects = ConcurrentHashMap<String, Subject>()
    @Volatile private var index: ContentIndex? = null

    private fun read(path: String): String =
        context.assets.open("content/$path").bufferedReader(Charsets.UTF_8).use { it.readText() }

    suspend fun index(): ContentIndex = index ?: withContext(Dispatchers.IO) {
        json.decodeFromString<ContentIndex>(read("index.json")).also { index = it }
    }

    suspend fun subject(id: String): Subject = subjects[id] ?: withContext(Dispatchers.IO) {
        json.decodeFromString<Subject>(read("subjects/$id.json")).also { subjects[id] = it }
    }
}
