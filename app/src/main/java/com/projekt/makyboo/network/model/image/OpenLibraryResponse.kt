package com.projekt.makyboo.network.model.image

import kotlinx.serialization.Serializable

@Serializable
data class OpenLibraryResponse(
    val docs : List<OpenLibraryBook> = emptyList()
)
