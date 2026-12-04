package com.projekt.makyboo.network

import com.projekt.makyboo.network.model.books.BookResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class BooksApi(private val client : HttpClient) {

    suspend fun getBooks(
        page : Int = 1
    ) : List<BookResult>{
        return client.get("https://gutendex.com/books/"){
            parameter("page",page)
        }.body()
    }





}