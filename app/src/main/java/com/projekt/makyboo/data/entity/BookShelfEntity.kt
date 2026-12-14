package com.projekt.makyboo.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "book_shelf_table",
    indices = [Index(value = ["name"])],
    primaryKeys = ["book_id", "name"],
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            onDelete = ForeignKey.CASCADE,
            parentColumns = ["gutenberg_id"],
            childColumns = ["book_id"]
        )
    ]
)
data class BookShelfEntity(
    @ColumnInfo("book_id") val bookId : Int,
    @ColumnInfo("name") val name : String
)
