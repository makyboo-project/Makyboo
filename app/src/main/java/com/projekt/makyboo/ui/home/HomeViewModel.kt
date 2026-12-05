package com.projekt.makyboo.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projekt.makyboo.network.BooksApi
import com.projekt.makyboo.network.HttpNetworkFactory
import com.projekt.makyboo.network.model.books.BookResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val api = BooksApi(HttpNetworkFactory.client)

    private val _books = MutableStateFlow<List<BookResult>>(emptyList())
    val books: StateFlow<List<BookResult>> = _books.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private var searchJob : Job? = null

    init {
        loadBooks()
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun loadBooks(search : String = _query.value) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            try {
                _books.value = api.getBooks(search = search)
            } catch (e : CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}