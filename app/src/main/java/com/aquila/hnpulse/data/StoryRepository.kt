package com.aquila.hnpulse.data

import com.aquila.hnpulse.dsa.LruCache
import java.io.IOException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlin.coroutines.cancellation.CancellationException

interface StoryRepository {
    suspend fun topStories(limit: Int = 30): List<Story>
}

/** Fetches ids, then items in parallel (structured concurrency). Items go through our own LRU cache. */
class HnStoryRepository(
    private val api: HnApi,
    private val cache: LruCache<Int, Story> = LruCache(256),
) : StoryRepository {

    override suspend fun topStories(limit: Int): List<Story> = coroutineScope {
        val ids = api.topStories().take(limit)
        val stories = ids.map { id -> async { fetch(id) } }
            .awaitAll()
            .filterNotNull()
            .filter { it.title.isNotBlank() }
        if (ids.isNotEmpty() && stories.isEmpty()) throw IOException("Could not load stories")
        stories
    }

    private suspend fun fetch(id: Int): Story? {
        cache.get(id)?.let { return it }
        return try {
            api.item(id)?.also { cache.put(id, it) }
        } catch (e: CancellationException) {
            throw e // never swallow cancellation
        } catch (e: IOException) {
            null // one bad item shouldn't fail the whole list
        }
    }
}
