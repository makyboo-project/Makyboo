package com.projekt.makyboo.network.model.books

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Formats(
    @SerialName("application++epub+zip") val applicationEpubZip: String? = null,
    @SerialName("application/octet-stream") val applicationOctetStream: String? = null,
    @SerialName("application/rdf+xml") val applicationRdfXml: String? = null,
    @SerialName("application/x-mobipocket-ebook") val applicationXMobiPocketEbook: String? = null,
    @SerialName("image/jpeg") val imageJpeg: String? = null,
    @SerialName("text/html") val textHtml: String? = null,
    @SerialName("text/plain; charset=us-ascii") val textPlainCharsetUsAscii : String? = null,
    @SerialName("text/plain; charset=utf-8") val textPlainCharsetUtf8: String? = null,
)