package com.projekt.makyboo.network.model.image

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenLibraryBook(
    val title : String? = null,
    @SerialName("author_name") val authorName : String? = null,
    @SerialName("cover_i") val coverId : Int? = null
)
