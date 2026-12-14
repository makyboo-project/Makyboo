package com.projekt.makyboo.tools

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PersonRecord(
    val name : String,
    @SerialName("birth_year") val birthYear : Int? = null,
    @SerialName("death_year") val deathYear : Int? = null
)

@Serializable
internal data class BookRecord(
    val id : Int,
    val title : String = "",
    val authors : List<PersonRecord> = emptyList(),
    val editors : List<PersonRecord> = emptyList(),
    val translators : List<PersonRecord> = emptyList(),
    val subjects : List<String> = emptyList(),
    val bookshelves : List<String> = emptyList(),
    val languages : List<String> = emptyList(),
    val copyright : Boolean? = null,
    @SerialName("media_type") val mediaType : String? = null,
    @SerialName("download_count") val downloadCount : Int? = null,
    val formats : Map<String, String> = emptyMap(),
    val summaries : List<String> = emptyList(),
)