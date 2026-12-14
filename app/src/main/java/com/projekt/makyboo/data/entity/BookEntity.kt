package com.projekt.makyboo.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "book_table",
    indices = [Index(value = ["download_count"])]
)
data class BookEntity(
    @PrimaryKey
    @ColumnInfo("gutenberg_ig") val gutenbergId : Int,
    @ColumnInfo("title") val title : String?,
    @ColumnInfo("download_count") val downloadCount : Int?,
    @ColumnInfo("copyright") val copyright : Boolean?,
    @ColumnInfo("media_type") val mediaType : String?
)
