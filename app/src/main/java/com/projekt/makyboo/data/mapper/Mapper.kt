package com.projekt.makyboo.data.mapper

import com.projekt.makyboo.data.model.BookListItem
import com.projekt.makyboo.data.model.BookWithDetails

fun BookWithDetails.toBookListItem(): BookListItem = BookListItem(
    id = book.gutenbergId,
    title = book.title,
    authors = authors.joinToString(", ") { it.name }.ifBlank { null },
    coverUrl = formats.firstOrNull { it.mimeType == "image/jpeg" }?.url,
    downloadCount = book.downloadCount,
)