package com.projekt.makyboo.ui.details

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.projekt.makyboo.MakybooApp
import com.projekt.makyboo.data.mapper.toBookDetailsUI
import com.projekt.makyboo.data.mapper.toSavedBookEntity
import com.projekt.makyboo.data.model.BookDetails
import com.projekt.makyboo.data.model.BookDetailsUi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val bookDao = (application as MakybooApp).container.database.bookDao()

    private val bookId = MutableStateFlow<Int?>(null)

    fun loadBook(id: Int) {
        bookId.value=id
    }

    private val details : StateFlow<BookDetails?> = bookId
        .filterNotNull()
        .flatMapLatest { id -> bookDao.getBooksDetails(id) }
        .map { it.firstOrNull() }
        .stateIn(
            scope = viewModelScope,
            initialValue = null,
            started = SharingStarted.WhileSubscribed(5_000)
        )

    val book: StateFlow<BookDetailsUi?> = details
        .map { it?.toBookDetailsUI() }
        .stateIn(
            scope = viewModelScope,
            initialValue = null,
            started = SharingStarted.WhileSubscribed(5_000)
        )

    val isSaved: StateFlow<Boolean> = bookId
        .filterNotNull()
        .flatMapLatest { id -> bookDao.isBookSaved(id) }
        .stateIn(
            scope = viewModelScope,
            initialValue = false,
            started = SharingStarted.WhileSubscribed(5_000)
        )

    fun toggleSave(){
        val currentId = details.value?:return
        viewModelScope.launch {
            if (isSaved.value) {
                bookDao.deleteBookById(currentId.book.gutenbergId)
            }else {
                bookDao.insertBook(currentId.toSavedBookEntity())
            }
        }
    }
}