package com.example.gitexplorer.data

import com.example.gitexplorer.data.api.RepoDto
import com.example.gitexplorer.data.db.BookmarkEntity
import java.util.Locale

data class RepoItem(
    val id: Long,
    val name: String,
    val fullName: String,
    val description: String,
    val htmlUrl: String,
    val stars: Int,
    val forks: Int,
    val openIssues: Int,
    val language: String,
    val topics: List<String>,
    val updatedDate: String,
    val ownerLogin: String,
    val ownerAvatarUrl: String,
    val isBookmarked: Boolean = false
)

fun RepoDto.toRepoItem(bookmarked: Boolean = false) = RepoItem(
    id = id,
    name = name,
    fullName = fullName,
    // GitHub иногда возвращает null вместо пустой строки
    description = description?.takeIf { it.isNotBlank() } ?: "Описание не указано",
    htmlUrl = htmlUrl,
    stars = stars,
    forks = forks,
    openIssues = openIssues,
    language = language ?: "Unknown",
    topics = topics.take(6),
    updatedDate = updatedAt.take(10),
    ownerLogin = owner.login,
    ownerAvatarUrl = owner.avatarUrl,
    isBookmarked = bookmarked
)

fun BookmarkEntity.toRepoItem() = RepoItem(
    id = id,
    name = name,
    fullName = fullName,
    description = description,
    htmlUrl = htmlUrl,
    stars = stars,
    forks = forks,
    openIssues = openIssues,
    language = language,
    topics = if (topicsCsv.isBlank()) emptyList() else topicsCsv.split(","),
    updatedDate = updatedDate,
    ownerLogin = ownerLogin,
    ownerAvatarUrl = ownerAvatarUrl,
    isBookmarked = true
)

fun RepoItem.toBookmarkEntity() = BookmarkEntity(
    id = id,
    name = name,
    fullName = fullName,
    description = description,
    htmlUrl = htmlUrl,
    stars = stars,
    forks = forks,
    openIssues = openIssues,
    language = language,
    topicsCsv = topics.joinToString(","),
    updatedDate = updatedDate,
    ownerLogin = ownerLogin,
    ownerAvatarUrl = ownerAvatarUrl
)

fun formatCompactCount(count: Int): String = when {
    count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000.0)
    count >= 1_000 -> String.format(Locale.US, "%.1fk", count / 1_000.0)
    else -> count.toString()
}
