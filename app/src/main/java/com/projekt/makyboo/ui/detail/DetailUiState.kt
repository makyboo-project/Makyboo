package com.projekt.makyboo.ui.detail

import com.projekt.makyboo.network.model.books.BookResult

data class DetailUiState (
    val item : BookResult? = null,
    val isLoading : Boolean = false,
    val error : String? = null
)