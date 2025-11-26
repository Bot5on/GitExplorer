package com.example.gitexplorer.data.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

data class SearchResponse(
    val items: List<RepoDto> = emptyList()
)

data class RepoDto(
    val id: Long,
    val name: String,
    @SerializedName("full_name") val fullName: String,
    val description: String?,
    @SerializedName("html_url") val htmlUrl: String,
    @SerializedName("stargazers_count") val stars: Int,
    @SerializedName("forks_count") val forks: Int,
    @SerializedName("open_issues_count") val openIssues: Int,
    val language: String?,
    val topics: List<String> = emptyList(),
    @SerializedName("updated_at") val updatedAt: String = "",
    val owner: OwnerDto
)

data class OwnerDto(
    val login: String,
    @SerializedName("avatar_url") val avatarUrl: String
)

interface GitHubApi {
    @GET("search/repositories")
    suspend fun searchRepositories(
        @Query("q") query: String,
        @Query("sort") sort: String = "stars",
        @Query("order") order: String = "desc",
        @Query("per_page") perPage: Int = 25
    ): SearchResponse
}
