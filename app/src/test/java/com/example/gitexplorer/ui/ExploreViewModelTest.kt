package com.example.gitexplorer.ui

import com.example.gitexplorer.data.GitRepository
import com.example.gitexplorer.data.RepoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExploreViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private class FakeGitRepository : GitRepository {
        private val saved = MutableStateFlow<List<RepoItem>>(emptyList())
        var shouldFail = false

        private val sample = listOf(
            RepoItem(1, "compose-samples", "android/compose-samples", "Official samples", "https://github.com/android/compose-samples", 19200, 4100, 12, "Kotlin", listOf("compose"), "2025-11-01", "android", ""),
            RepoItem(2, "fastapi", "tiangolo/fastapi", "Python web framework", "https://github.com/tiangolo/fastapi", 78000, 6700, 50, "Python", listOf("api"), "2025-11-12", "tiangolo", "")
        )

        override fun observeBookmarks(): Flow<List<RepoItem>> = saved

        override suspend fun searchRepos(query: String, language: String?): Result<List<RepoItem>> {
            if (shouldFail) return Result.failure(Exception("Нет сети"))
            val filtered = sample.filter {
                language == null || language == "Все" || it.language == language
            }
            return Result.success(filtered)
        }

        override suspend fun toggleBookmark(repo: RepoItem) {
            saved.value = if (repo.isBookmarked) {
                saved.value.filterNot { it.id == repo.id }
            } else {
                saved.value + repo.copy(isBookmarked = true)
            }
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `selectLanguage filters results and toggleBookmark saves offline`() = runTest {
        val repo = FakeGitRepository()
        val vm = ExploreViewModel(repo)
        val job = launch { vm.uiState.collect() }
        advanceUntilIdle()

        assertEquals(2, vm.uiState.value.repos.size)

        vm.selectLanguage("Kotlin")
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.repos.size)
        assertEquals("compose-samples", vm.uiState.value.repos.first().name)

        vm.toggleBookmark(vm.uiState.value.repos.first())
        advanceUntilIdle()
        assertTrue(vm.uiState.value.repos.first().isBookmarked)
        assertEquals(1, vm.uiState.value.bookmarks.size)

        job.cancel()
    }

    @Test
    fun `network error updates error field without crashing`() = runTest {
        val repo = FakeGitRepository().apply { shouldFail = true }
        val vm = ExploreViewModel(repo)
        val job = launch { vm.uiState.collect() }
        advanceUntilIdle()

        assertEquals("Нет сети", vm.uiState.value.error)
        job.cancel()
    }
}
