package com.projekt.makyboo.data.mapper

import com.projekt.makyboo.data.entity.PersonEntity
import com.projekt.makyboo.data.entity.SavedBookEntity
import com.projekt.makyboo.data.model.BookDetails
import com.projekt.makyboo.data.model.BookDetailsUi
import com.projekt.makyboo.data.model.BookListItem
import com.projekt.makyboo.data.model.BookWithDetails

fun BookWithDetails.toBookListItem(): BookListItem = BookListItem(
    id = book.gutenbergId,
    title = book.title,
    authors = authors.joinToString(", ") { it.name }.ifBlank { null },
    coverUrl = formats.firstOrNull { it.mimeType == "image/jpeg" }?.url,
    downloadCount = book.downloadCount,
)

fun BookDetails.toBookDetailsUI(): BookDetailsUi = BookDetailsUi(
    id = book.gutenbergId,
    title = book.title,
    authors = authors.map { it.toPersonEntity() },
    language = languages.map { it.code },
    downloadCount = book.downloadCount?:0,
    summary = summaries.firstOrNull()?.text,
    bookshelves = shelves.map { it.name },
    subjects = subjects.map { it.name },
    coverUrl = formats.firstOrNull { it.mimeType=="image/jpeg" }?.url
)

private fun PersonEntity.toPersonEntity(): String{
    val name=name.split(", ").reversed().joinToString(" ")
    return when {
        birthYear!=null && deathYear!=null -> "$name ($birthYear-$deathYear)"
        birthYear!=null -> "$name ($birthYear-)"
        deathYear!=null -> "$name (-$deathYear)"
        else -> name
    }
}

fun BookDetails.toSavedBookEntity(): SavedBookEntity = SavedBookEntity(
    authors = authors.joinToString { it.toPersonEntity() },
    coverUrl = formats.firstOrNull { it.mimeType=="image/jpeg" }?.url.orEmpty(),
    downloadCount = book.downloadCount?:0,
    id = book.gutenbergId,
    languages = languages.joinToString(", ") { it.code },
    summary = summaries.firstOrNull()?.text.orEmpty(),
    title = book.title.orEmpty(),
)