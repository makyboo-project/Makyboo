package com.projekt.makyboo.ui.home

import com.projekt.makyboo.network.model.books.BookResult

data class BookUiState(
    val books : List<BookResult> = emptyList(),
    val isLoading : Boolean = false,
    val error : String? = null
)
