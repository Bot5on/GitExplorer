package com.example.gitexplorer.data

import com.example.gitexplorer.data.api.GitHubApi
import com.example.gitexplorer.data.db.BookmarkDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

interface GitRepository {
    fun observeBookmarks(): Flow<List<RepoItem>>
    suspend fun searchRepos(query: String, language: String?): Result<List<RepoItem>>
    suspend fun toggleBookmark(repo: RepoItem)
}

@Singleton
class GitRepositoryImpl @Inject constructor(
    private val api: GitHubApi,
    private val bookmarkDao: BookmarkDao
) : GitRepository {

    override fun observeBookmarks(): Flow<List<RepoItem>> =
        bookmarkDao.observeAll().map { list -> list.map { it.toRepoItem() } }

    override suspend fun searchRepos(query: String, language: String?): Result<List<RepoItem>> {
        val cleanQuery = query.trim().ifBlank { "android" }
        val fullQuery = if (language != null && language != "Все") {
            "$cleanQuery language:${language.lowercase()}"
        } else {
            cleanQuery
        }

        return try {
            val response = api.searchRepositories(query = fullQuery)
            Result.success(response.items.map { it.toRepoItem() })
        } catch (e: HttpException) {
            val msg = if (e.code() == 403) {
                "Лимит запросов GitHub исчерпан. Попробуй через минуту — закладки работают офлайн."
            } else {
                "Ошибка сервера GitHub (${e.code()})"
            }
            Result.failure(Exception(msg))
        } catch (_: IOException) {
            Result.failure(Exception("Нет подключения к интернету. Открой вкладку «Закладки»."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Не удалось загрузить репозитории"))
        }
    }

    override suspend fun toggleBookmark(repo: RepoItem) {
        if (repo.isBookmarked) {
            bookmarkDao.deleteById(repo.id)
        } else {
            bookmarkDao.insert(repo.toBookmarkEntity())
        }
    }
}
