package com.projekt.makyboo.data.model

import androidx.room3.Embedded
import androidx.room3.Junction
import androidx.room3.Relation
import com.projekt.makyboo.data.entity.BookAuthorEntity
import com.projekt.makyboo.data.entity.BookEntity
import com.projekt.makyboo.data.entity.BookFormatEntity
import com.projekt.makyboo.data.entity.PersonEntity

data class BookWithDetails(
    @Embedded val book : BookEntity,
    @Relation(
        entity = PersonEntity::class,
        parentColumns = ["gutenberg_id"],
        entityColumns = ["id"],
        associateBy = Junction(
            value = BookAuthorEntity::class,
            parentColumns = ["book_id"],
            entityColumns = ["person_id"]
        )
    )
    val authors : List<PersonEntity>,
    @Relation(
        entity = BookFormatEntity::class,
        parentColumns = ["gutenberg_id"],
        entityColumns = ["book_id"]
    )
    val formats : List<BookFormatEntity>
)
