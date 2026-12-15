package com.projekt.makyboo.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {

    @Serializable
    data object Home : Route

    @Serializable
    data class Search(val query : String) : Route

    @Serializable
    data object Onboarding : Route

    @Serializable
    data class ReadingTracker(val bookId : Int, val bookTitle : String) : Route

    @Serializable
    data object SavedBooks : Route

    @Serializable
    data class BookDetails(val bookId : Int) : Route

}