package com.projekt.makyboo.network.model.books

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookResult(
    @SerialName("authors") val authors: List<Author> = emptyList(),
    @SerialName("bookshelves") val bookshelves: List<String> = emptyList(),
    @SerialName("copyright") val copyright: Boolean? = false,
    @SerialName("download_count") val downloadCount: Int? = null,
    @SerialName("editors") val editors: List<Editor> = emptyList(),
    @SerialName("formats") val formats: Formats? = null,
    @SerialName("id") val id: Int? = null,
    @SerialName("languages") val languages: List<String> = emptyList(),
    @SerialName("media_type") val mediaType: String? = null,
    @SerialName("subject") val subjects: List<String> = emptyList(),
    @SerialName("summaries") val summaries: List<String> = emptyList(),
    @SerialName("title") val title: String? = null,
    @SerialName("translators") val translators: List<Translator> = emptyList(),
)