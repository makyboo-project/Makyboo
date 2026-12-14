package com.projekt.makyboo.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.util.copy
import com.projekt.makyboo.network.BooksApi
import com.projekt.makyboo.network.HttpNetworkFactory
import com.projekt.makyboo.ui.home.BookUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class DetailViewModel : ViewModel(){

    private val api = BooksApi(HttpNetworkFactory.client)

    private val _books = MutableStateFlow(DetailUiState())
    val books: StateFlow<DetailUiState> = _books.asStateFlow()

    private var job : Job? = null

    fun loadBooks(id: Int) {
        job?.cancel()
        job = viewModelScope.launch {
            _books.update { it.copy(isLoading = true, error = null) }
            try {
                val result = api.getBookById(id)
                _books.update { it.copy(isLoading = false, item = result) }
            } catch (e : CancellationException) {
                throw e
            } catch (e: Exception) {
                _books.update { it.copy(isLoading = false, error = e.message ?: "Error") }
            }
        }
    }


}