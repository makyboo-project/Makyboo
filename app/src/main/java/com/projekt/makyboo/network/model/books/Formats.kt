package com.projekt.makyboo.network.model.books

import kotlinx.serialization.SerialName

data class Formats(
    @SerialName("application/epub+zip") val applicationEpubZip: String,
    val application/octet-stream: String,
    val application/rdf+xml: String,
    val application/x-mobipocket-ebook: String,
    val image/jpeg: String,
    val text/html: String,
    val text/plain; charset=us-ascii: String,
    val text/plain; charset=utf-8: String
)