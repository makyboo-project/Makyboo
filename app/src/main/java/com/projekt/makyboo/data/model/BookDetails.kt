package com.projekt.makyboo.data.model

import androidx.room3.Embedded
import androidx.room3.Junction
import androidx.room3.Relation
import com.projekt.makyboo.data.entity.BookAuthorEntity
import com.projekt.makyboo.data.entity.BookEntity
import com.projekt.makyboo.data.entity.BookFormatEntity
import com.projekt.makyboo.data.entity.BookLanguageEntity
import com.projekt.makyboo.data.entity.BookShelfEntity
import com.projekt.makyboo.data.entity.BookSubjectEntity
import com.projekt.makyboo.data.entity.BookSummaryEntity
import com.projekt.makyboo.data.entity.PersonEntity

data class BookDetails(
    @Embedded val book : BookEntity,
    @Relation(
        entity = PersonEntity::class,
        associateBy = Junction(
            value = BookAuthorEntity::class,
            parentColumns = ["book_id"],
            entityColumns = ["person_id"]
        ),
        entityColumns = ["id"],
        parentColumns = ["gutenberg_id"]
    )
    val authors : List<PersonEntity>,
    @Relation(
        parentColumns = ["gutenberg_id"],
        entityColumns = ["book_id"],
        entity = BookFormatEntity::class
    )
    val formats : List<BookFormatEntity>,
    @Relation(
        entity = BookSummaryEntity::class,
        parentColumns = ["gutenberg_id"],
        entityColumns = ["book_id"]
    )
    val summaries : List<BookSummaryEntity>,
    @Relation(
        entity = BookLanguageEntity::class,
        parentColumns = ["gutenberg_id"],
        entityColumns = ["book_id"]
    )
    val languages : List<BookLanguageEntity>,
    @Relation(
        entity = BookSubjectEntity::class,
        entityColumns = ["book_id"],
        parentColumns = ["gutenberg_id"]
    )
    val subjects : List<BookSubjectEntity>,
    @Relation(
        parentColumns = ["gutenberg_id"],
        entityColumns = ["book_id"],
        entity = BookShelfEntity::class
    )
    val shelves : List<BookShelfEntity>
)
