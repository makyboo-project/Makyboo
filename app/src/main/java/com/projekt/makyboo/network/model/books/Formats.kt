package com.projekt.makyboo.network.model.books

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class Formats(
    @SerialName("application++epub+zip") val applicationEpubZip: String? = null,
    @SerialName("pplication/octet-stream") val applicationOctetStream: String? = null,
    @SerialName("application/rdf+xml") val applicationRdfXml: String? = null,
    @SerialName("application/x-mobipocket-ebook") val applicationX val mobipocketEbook: String? = null,
    @SerialName("image/jpeg") val imageJpeg: String? = null,
    @SerialName("text/html") val textHtml: String? = null,
    @SerialName("text/plain") val textPlain; charset=us-asciival : String? = null,
    val text/plain; charset=utf-8: String
)