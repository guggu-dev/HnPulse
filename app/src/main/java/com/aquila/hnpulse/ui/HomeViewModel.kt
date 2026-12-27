package com.aquila.hnpulse.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aquila.hnpulse.data.BookmarkStore
import com.aquila.hnpulse.data.Story
import com.aquila.hnpulse.data.StoryRepository
import com.aquila.hnpulse.dsa.TitleIndex
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class HomeUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val query: String = "",
    val savedOnly: Boolean = false,
    val bookmarks: Set<Int> = emptySet(),
    val visible: List<Story> = emptyList(),
)

class HomeViewModel(
    private val repo: StoryRepository,
    private val bookmarks: BookmarkStore,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private var all: List<Story> = emptyList()
    private var index = TitleIndex()

    init {
        viewModelScope.launch {
            bookmarks.ids.collect { b -> _state.update { applyFilters(it.copy(bookmarks = b)) } }
        }
        refresh()
    }

    fun story(id: Int): Story? = all.firstOrNull { it.id == id }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val stories = repo.topStories()
                all = stories
                index = TitleIndex().also { idx -> stories.forEach { idx.add(it.id, it.title) } }
                _state.update { applyFilters(it.copy(loading = false)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message ?: "Something went wrong") }
            }
        }
    }

    fun onQuery(q: String) = _state.update { applyFilters(it.copy(query = q)) }
    fun toggleSavedOnly() = _state.update { applyFilters(it.copy(savedOnly = !it.savedOnly)) }
    fun toggleBookmark(id: Int) { viewModelScope.launch { bookmarks.toggle(id) } }

    private fun applyFilters(s: HomeUiState): HomeUiState {
        val matching = index.search(s.query)
        val v = all.filter { (matching == null || it.id in matching) && (!s.savedOnly || it.id in s.bookmarks) }
        return s.copy(visible = v)
    }
}
