package com.projekt.makyboo.ui.details

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projekt.makyboo.MakybooApp
import com.projekt.makyboo.data.model.BookDetails
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

class BookDetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val bookDao = (application as MakybooApp).container.database.bookDao()
    private val bookId = MutableStateFlow<Int?>(null)
    fun loadBook(Id: Int) {
        bookId.value=Id
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val details: StateFlow<BookDetails?> = bookId
        .filterNotNull()
        .flatMapLatest { Id -> bookDao.getBooksDetails(Id) }
        .map { it.firstOrNull() }
        .stateIn(
            scope = viewModelScope,
            initialValue = null,
            started = SharingStarted.WhileSubscribed(5_000)
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val isSaved: StateFlow<Boolean> = bookId
        .filterNotNull()
        .flatMapLatest { Id->bookDao.isBookSaved(Id) }
        .stateIn(
            scope = viewModelScope,
            initialValue = null,
            started = SharingStarted.WhileSubscribed(5_000)
        )

    fun toggleSave(){
        val currentId = details.value?:return
        viewModelScope.launch {
            if (isSaved.value) {
                bookDao.deleteBookById()
            }else {
                bookDao.insertBook()
            }
        }
    }
}