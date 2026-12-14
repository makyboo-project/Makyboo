package com.projekt.makyboo.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "book_summary_table",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            onDelete = ForeignKey.CASCADE,
            parentColumns = ["gutenberg_id"],
            childColumns = ["book_id"]
        )
    ],
    indices = [Index(value = ["book_id"])]
)
data class BookSummaryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo("id") val id : Long = 0,
    @ColumnInfo("book_id") val bookId : Int,
    @ColumnInfo("text") val text : String
)
