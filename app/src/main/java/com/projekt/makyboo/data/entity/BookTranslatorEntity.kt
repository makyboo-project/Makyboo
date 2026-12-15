package com.projekt.makyboo.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "book_translator_entity",
    primaryKeys = ["book_id", "person_id"],
    indices = [Index(value = ["person_id"])],
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            onDelete = ForeignKey.CASCADE,
            childColumns = ["book_id"],
            parentColumns = ["gutenberg_id"]
        ),
        ForeignKey(
            entity = PersonEntity::class,
            onDelete = ForeignKey.CASCADE,
            childColumns = ["person_id"],
            parentColumns = ["id"]
        )
    ]
)
data class BookTranslatorEntity(
    @ColumnInfo("book_id") val bookId : Int,
    @ColumnInfo("person_id") val personId : Long
)
