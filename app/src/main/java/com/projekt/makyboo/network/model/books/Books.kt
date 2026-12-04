package com.projekt.makyboo.network.model.books

data class Books(
    val count: Int,
    val next: String,
    val previous: Any,
    val results: List<Result>
)