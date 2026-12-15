package com.projekt.makyboo.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "book_subject_table",
    primaryKeys = ["book_id", "name"],
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            onDelete = ForeignKey.CASCADE,
            childColumns = ["book_id"],
            parentColumns = ["gutenberg_id"]
        )
    ],
    indices = [Index(value = ["name"])]
)
data class BookSubjectEntity(
    @ColumnInfo("book_id") val bookId : Int,
    @ColumnInfo("name") val name : String
)
