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

    private val BASE_URL = "https://gutendex.com/books/"

    suspend fun getBooks(page: Int = 1, search: String? = null): List<BookResult> {
        val response = client.get(BASE_URL) {
            parameter("page", page)
            if (!search.isNullOrBlank()) parameter("search", search)
        }
        Log.d("BooksApi", "${response.request.call}")
        return response.body<Books>().results
    }

    suspend fun getBookById(id : Int): BookResult {
        return client.get("$BASE_URL$id").body()
    }
}