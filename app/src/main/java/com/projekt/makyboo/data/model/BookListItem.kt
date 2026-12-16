package com.projekt.makyboo.data.model

data class BookListItem(
    val id : Int,
    val title : String?,
    val authors : String?,
    val coverUrl : String?,
    val downloadCount : Int?
)