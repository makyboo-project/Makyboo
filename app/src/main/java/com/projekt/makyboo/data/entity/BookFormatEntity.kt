package com.projekt.makyboo.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "book_format_entity",
    primaryKeys = ["book_id", "mime_type"],
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            onDelete = ForeignKey.CASCADE,
            childColumns = ["book_id"],
            parentColumns = ["gutenberg_id"]
        )
    ],
    indices = [Index(value = ["mime_type"])]
)
data class BookFormatEntity(
    @ColumnInfo("book_id") val bookId: Int,
    @ColumnInfo("mime_type") val mimeType : String,
    @ColumnInfo("url") val url : String
)
