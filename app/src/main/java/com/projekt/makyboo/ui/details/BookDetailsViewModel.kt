package com.projekt.makyboo.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projekt.makyboo.network.BooksApi
import com.projekt.makyboo.network.HttpNetworkFactory
import com.projekt.makyboo.network.model.books.BookResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookDetailsUiState(
    val isLoading: Boolean = false,
    val book: BookResult? = null,
    val error: String? = null
)

class BookDetailsViewModel : ViewModel() {

    private val api = BooksApi(HttpNetworkFactory.client)

    private val _uiState = MutableStateFlow(BookDetailsUiState())
    val uiState: StateFlow<BookDetailsUiState> = _uiState.asStateFlow()

    fun loadBook(bookId: Int) {
        if (_uiState.value.book?.id == bookId) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = api.getBookById(bookId)
                _uiState.update { it.copy(isLoading = false, book = result) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Błąd pobierania książki")
                }
            }
        }
    }
}