package com.projekt.makyboo.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "saved_books_table")
data class SavedBookEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val authors: String,
    val coverUrl: String,
    val summary: String,
    val languages: String,
    val downloadCount: Int
)