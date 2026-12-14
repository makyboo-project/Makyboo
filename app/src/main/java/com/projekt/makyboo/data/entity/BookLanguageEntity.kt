package com.projekt.makyboo.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "book_language_table",
    primaryKeys = ["book_id", "code"],
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["gutenberg_id"],
            childColumns = ["book_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["code"])]
)
data class BookLanguageEntity(
    @ColumnInfo("book_id") val bookId : Int,
    @ColumnInfo("code") val code : String
)
