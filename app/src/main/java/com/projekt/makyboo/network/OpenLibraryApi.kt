package com.projekt.makyboo.network

import com.projekt.makyboo.network.model.image.OpenLibraryBook
import com.projekt.makyboo.network.model.image.OpenLibraryResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class OpenLibraryApi(private val client : HttpClient) {

    suspend fun searchBooks(
        title : String,
        author : String
    ) : List<OpenLibraryBook> {
        return client.get("https://openlibrary.org/search.json") {
            parameter("title", title)
            parameter("author", author)
        }.body<OpenLibraryResponse>().docs
    }

    fun getCoverId(coverId : Int) : String {
        return "https://covers.openlibrary.org/b/id/$coverId-L.jpg"
    }

}