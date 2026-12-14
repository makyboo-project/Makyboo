package com.projekt.makyboo.data.import

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CatalogPersonDto(
    val name : String,
    @SerialName("birth_year") val birthYear : Int? = null,
    @SerialName("death_year") val deathYear : Int? = null
)

@Serializable
data class CatalogBookDto(
    val id : Int,
    val title : String = "",
    val authors : List<CatalogPersonDto> = emptyList(),
    val editors : List<CatalogPersonDto> = emptyList(),
    val translators : List<CatalogPersonDto> = emptyList(),
    val subjects : List<String> = emptyList(),
    val bookshelves : List<String> = emptyList(),
    val languages : List<String> = emptyList(),
    val copyright : Boolean? = null,
    @SerialName("media_type") val mediaType : String? = null,
    @SerialName("download_count") val downloadCount : Int? = null,
    val formats : Map<String, String> = emptyMap(),
    val summaries : List<String> = emptyList(),
)