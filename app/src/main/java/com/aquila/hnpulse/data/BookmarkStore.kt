package com.aquila.hnpulse.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface BookmarkStore {
    val ids: Flow<Set<Int>>
    suspend fun toggle(id: Int)
}

private val Context.bookmarkDs by preferencesDataStore("bookmarks")

class DataStoreBookmarkStore(private val context: Context) : BookmarkStore {
    private val key = stringSetPreferencesKey("ids")

    override val ids: Flow<Set<Int>> = context.bookmarkDs.data.map { p ->
        p[key].orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    }

    override suspend fun toggle(id: Int) {
        context.bookmarkDs.edit { p ->
            val cur = p[key].orEmpty()
            val s = id.toString()
            p[key] = if (s in cur) cur - s else cur + s
        }
    }
}
