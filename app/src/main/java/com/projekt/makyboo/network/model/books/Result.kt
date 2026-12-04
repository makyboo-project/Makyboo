package com.projekt.makyboo.network.model.books

data class Result(
    val authors: List<Author>,
    val bookshelves: List<String>,
    val copyright: Boolean,
    val download_count: Int,
    val editors: List<Editor>,
    val formats: Formats,
    val id: Int,
    val languages: List<String>,
    val media_type: String,
    val subjects: List<String>,
    val summaries: List<String>,
    val title: String,
    val translators: List<Translator>
)