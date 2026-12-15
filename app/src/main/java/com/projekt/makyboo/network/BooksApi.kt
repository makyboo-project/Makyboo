package com.projekt.makyboo.network

import android.util.Log
import com.projekt.makyboo.network.model.books.BookResult
import com.projekt.makyboo.network.model.books.Books
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.request

class BooksApi(private val client: HttpClient) {

    suspend fun getBooks(page: Int = 1, search: String? = null): List<BookResult> {
        val response = client.get("https://gutendex.com/books/") {
            parameter("page", page)
            if (!search.isNullOrBlank()) parameter("search", search)
        }
        Log.d("BooksApi", "${response.request.call}")
        return response.body<Books>().results
    }

    suspend fun getBookById(id: Int): BookResult {
        val response = client.get("https://gutendex.com/books/$id/")
        Log.d("BooksApi", "${response.request.call}")
        return response.body<BookResult>()
    }
}