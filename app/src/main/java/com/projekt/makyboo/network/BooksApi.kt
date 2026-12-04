package com.projekt.makyboo.network

import com.projekt.makyboo.network.model.books.BookResult
import com.projekt.makyboo.network.model.books.Books
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class BooksApi(private val client: HttpClient) {

    suspend fun getBooks(page: Int = 1, search: String? = null): List<BookResult> {
        val response: Books = client.get("https://gutendex.com/books/") {
            parameter("page", page)
            if (!search.isNullOrBlank()) parameter("search", search)
        }.body()
        return response.results
    }
}