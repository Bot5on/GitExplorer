package com.example.gitexplorer.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val fullName: String,
    val description: String,
    val htmlUrl: String,
    val stars: Int,
    val forks: Int,
    val openIssues: Int,
    val language: String,
    val topicsCsv: String,
    val updatedDate: String,
    val ownerLogin: String,
    val ownerAvatarUrl: String,
    val savedAt: Long = System.currentTimeMillis()
)
