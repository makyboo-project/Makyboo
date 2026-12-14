package com.projekt.makyboo.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "book_author_table",
    primaryKeys = ["book_id", "person_id"],
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["gutenberg_id"],
            onDelete = ForeignKey.CASCADE,
            childColumns = ["book_id"]
        ),
        ForeignKey(
            onDelete = ForeignKey.CASCADE,
            entity = PersonEntity::class,
            parentColumns = ["id"],
            childColumns = ["person_id"]
        )
    ],
    indices = [Index(value = ["person_id"])]
)
data class BookAuthorEntity(
    @ColumnInfo("book_id")
    val bookId : Int,
    @ColumnInfo("person_id")
    val personId : Long
)
