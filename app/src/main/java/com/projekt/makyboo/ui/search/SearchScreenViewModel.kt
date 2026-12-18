package com.projekt.makyboo.ui.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.projekt.makyboo.MakybooApp
import com.projekt.makyboo.data.dao.BookDao
import com.projekt.makyboo.data.mapper.toBookListItem
import com.projekt.makyboo.data.model.BookListItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Duration.Companion.milliseconds

class SearchScreenViewModel(application: Application): AndroidViewModel(application) {

    private val bookDao = (application as MakybooApp).container.database.bookDao()
    private val _query = MutableStateFlow("")

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val books : StateFlow<List<BookListItem>?> = _query
        .debounce(5_00.milliseconds)
        .distinctUntilChanged()
        .flatMapLatest { text ->
            bookDao.getBooks(text.trim())
        }
        .map { rows -> rows.map { it.toBookListItem() } }
        .stateIn(
            scope = viewModelScope,
            initialValue = null,
            started = SharingStarted.WhileSubscribed(5_000)
        )
    fun onQueryChange(newQuery: String){
        _query.value = newQuery
    }

}