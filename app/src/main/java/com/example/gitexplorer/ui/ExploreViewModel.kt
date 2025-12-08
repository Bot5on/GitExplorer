package com.example.gitexplorer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gitexplorer.data.GitRepository
import com.example.gitexplorer.data.RepoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

val filterLanguages = listOf("Все", "Kotlin", "Python", "JavaScript", "Java", "C++")

data class ExploreUiState(
    val query: String = "android compose",
    val selectedLanguage: String = "Все",
    val isLoading: Boolean = false,
    val error: String? = null,
    val repos: List<RepoItem> = emptyList(),
    val bookmarks: List<RepoItem> = emptyList(),
    val selectedRepo: RepoItem? = null
)

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val repository: GitRepository
) : ViewModel() {

    private val query = MutableStateFlow("android compose")
    private val selectedLanguage = MutableStateFlow("Все")
    private val isLoading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val rawRepos = MutableStateFlow<List<RepoItem>>(emptyList())
    private val selectedRepoId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<ExploreUiState> = combine(
        query,
        selectedLanguage,
        combine(isLoading, error, rawRepos) { loading, err, repos -> Triple(loading, err, repos) },
        repository.observeBookmarks(),
        selectedRepoId
    ) { q, lang, status, bookmarks, selectedId ->
        val (loading, err, repos) = status
        val bookmarkIds = bookmarks.map { it.id }.toSet()
        val mergedRepos = repos.map { it.copy(isBookmarked = it.id in bookmarkIds) }
        val selected = mergedRepos.firstOrNull { it.id == selectedId }
            ?: bookmarks.firstOrNull { it.id == selectedId }

        ExploreUiState(
            query = q,
            selectedLanguage = lang,
            isLoading = loading,
            error = err,
            repos = mergedRepos,
            bookmarks = bookmarks,
            selectedRepo = selected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExploreUiState(isLoading = true)
    )

    init {
        search()
    }

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun selectLanguage(lang: String) {
        selectedLanguage.value = lang
        search()
    }

    fun search() {
        viewModelScope.launch {
            isLoading.value = true
            error.value = null
            val result = repository.searchRepos(query.value, selectedLanguage.value)
            result
                .onSuccess { list -> rawRepos.value = list }
                .onFailure { e -> error.value = e.message }
            isLoading.value = false
        }
    }

    fun toggleBookmark(repo: RepoItem) {
        viewModelScope.launch {
            repository.toggleBookmark(repo)
        }
    }

    fun openDetails(repo: RepoItem) {
        selectedRepoId.value = repo.id
    }

    fun closeDetails() {
        selectedRepoId.value = null
    }
}
