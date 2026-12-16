package com.projekt.makyboo.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projekt.makyboo.MakybooApp
import com.projekt.makyboo.data.model.BookListItem
import com.projekt.makyboo.network.HttpNetworkFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val bookDao = (application as MakybooApp).container.database.bookDao()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val books : StateFlow<List<BookListItem>?> = bookDao.getBooks()
        .stateIn(
            scope = viewModelScope,
            initialValue = null,
            started = SharingStarted.WhileSubscribed(5_000)
        )

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun loadBooks(search : String = _query.value) {
        _query.value = search
    }
}
