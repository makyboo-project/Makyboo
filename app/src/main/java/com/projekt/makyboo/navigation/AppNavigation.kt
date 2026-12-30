package com.projekt.makyboo.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.projekt.makyboo.MakybooApp
import com.projekt.makyboo.ui.details.BookDetailsScreen
import com.projekt.makyboo.ui.home.HomeScreen
import com.projekt.makyboo.ui.onboarding.OnboardingScreen
import com.projekt.makyboo.ui.saved.SavedBooksScreen
import com.projekt.makyboo.ui.search.SearchScreen
import com.projekt.makyboo.ui.tracker.ReadingTrackerScreen
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Composable
fun AppNavigation(modifier : Modifier = Modifier) {
    val app = LocalContext.current.applicationContext as MakybooApp
    val startRoute : Route =
        if (app.container.importManager.isImported) Route.Home else Route.Onboarding

    val rootBackStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Route.Onboarding::class)
                    subclass(Route.Home::class)
                    subclass(Route.Search::class)
                    subclass(Route.BookDetails::class)
                    subclass(Route.ReadingTracker::class)
                    subclass(Route.SavedBooks::class)
                }
            }
        },
        startRoute
    )

    fun navigateTo(route : Route) {
        if (rootBackStack.lastOrNull() != route) {
            rootBackStack.add(route)
        }
    }

    fun navigateBack() {
        if (rootBackStack.size > 1) {
            rootBackStack.removeAt(rootBackStack.lastIndex)
        }
    }

    fun openHome() {
        rootBackStack[rootBackStack.lastIndex] = Route.Home
    }

    NavDisplay(
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        transitionSpec = {
            slideInHorizontally { it } togetherWith
                    slideOutHorizontally { -it }
        },
        popTransitionSpec = {
            slideInHorizontally { -it } togetherWith
                    slideOutHorizontally { it }
        },
        modifier = modifier,
        backStack = rootBackStack,
        onBack = { navigateBack() },
        entryProvider = entryProvider {
            entry<Route.Onboarding> {
                OnboardingScreen(onFinished = ::openHome)
            }
            entry<Route.Home> {
                HomeScreen(
                    onItemClick = { id ->
                        navigateTo(Route.BookDetails(id))
                    },
                    onSearchClick = { query ->
                        navigateTo(Route.Search(query))
                    }
                )
            }
            entry<Route.Search> { key ->
                SearchScreen(
                    query = key.query,
                    onBack = ::navigateBack,
                    onItemClick = { id ->
                        navigateTo(Route.BookDetails(id))
                    }
                )
            }
            entry<Route.BookDetails> { key ->
                BookDetailsScreen(
                    bookId = key.bookId,
                    onBack = ::navigateBack,
                    onOpenTracker = { id, title ->
                        navigateTo(Route.ReadingTracker(id, title))
                    },
                    onOpenSavedBooks = {
                        navigateTo(Route.SavedBooks)
                    }
                )
            }
            entry<Route.ReadingTracker> { key ->
                ReadingTrackerScreen(
                    bookId = key.bookId,
                    bookTitle = key.bookTitle,
                    onBack = ::navigateBack
                )
            }
            entry<Route.SavedBooks> {
                SavedBooksScreen(
                    onBack = ::navigateBack,
                    onItemClick = { id ->
                        navigateTo(Route.BookDetails(id))
                    }
                )
            }
        }
    )
}