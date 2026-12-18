package com.projekt.makyboo.data.model

data class BookDetailsUi(
    val id : Int,
    val title : String?,
    val authors : List<String>,
    val coverUrl : String?,
    val summary : String?,
    val language : List<String>,
    val subjects : List<String>,
    val bookshelves : List<String>,
    val downloadCount : Int
)
