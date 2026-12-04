package com.projekt.makyboo.network.model.books

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Translator(
    @SerialName("birth_year") val birthYear: Int? = null,
    @SerialName("death_year") val deathYear: Int? = null,
    @SerialName("name") val name: String? = null,
)