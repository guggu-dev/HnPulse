package com.aquila.hnpulse

import com.aquila.hnpulse.data.BookmarkStore
import com.aquila.hnpulse.data.Story
import com.aquila.hnpulse.data.StoryRepository
import com.aquila.hnpulse.ui.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private class FakeRepo(var result: Result<List<Story>>) : StoryRepository {
        override suspend fun topStories(limit: Int) = result.getOrThrow()
    }

    private class FakeBookmarks : BookmarkStore {
        val flow = MutableStateFlow<Set<Int>>(emptySet())
        override val ids: Flow<Set<Int>> = flow
        override suspend fun toggle(id: Int) { flow.value = if (id in flow.value) flow.value - id else flow.value + id }
    }

    private val stories = listOf(
        Story(1, "Kotlin 2.0 released"),
        Story(2, "Swift concurrency deep dive"),
        Story(3, "Why Kotlin Multiplatform matters"),
    )

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun loadsStories() {
        val vm = HomeViewModel(FakeRepo(Result.success(stories)), FakeBookmarks())
        assertFalse(vm.state.value.loading)
        assertEquals(3, vm.state.value.visible.size)
    }

    @Test fun searchFilters() {
        val vm = HomeViewModel(FakeRepo(Result.success(stories)), FakeBookmarks())
        vm.onQuery("kotlin")
        assertEquals(listOf(1, 3), vm.state.value.visible.map { it.id })
    }

    @Test fun errorSurfacesInState() {
        val vm = HomeViewModel(FakeRepo(Result.failure(RuntimeException("boom"))), FakeBookmarks())
        assertNotNull(vm.state.value.error)
        assertFalse(vm.state.value.loading)
    }

    @Test fun savedOnlyShowsBookmarked() {
        val vm = HomeViewModel(FakeRepo(Result.success(stories)), FakeBookmarks())
        vm.toggleBookmark(2)
        vm.toggleSavedOnly()
        assertEquals(listOf(2), vm.state.value.visible.map { it.id })
    }

    @Test fun retryAfterErrorRecovers() {
        val repo = FakeRepo(Result.failure(RuntimeException("boom")))
        val vm = HomeViewModel(repo, FakeBookmarks())
        repo.result = Result.success(stories)
        vm.refresh()
        assertEquals(3, vm.state.value.visible.size)
        assertEquals(null, vm.state.value.error)
    }
}
