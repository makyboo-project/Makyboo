package com.projekt.makyboo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.projekt.makyboo.MakybooApp
import com.projekt.makyboo.ui.home.HomeScreen
import com.projekt.makyboo.ui.onboarding.OnboardingScreen
import com.projekt.makyboo.ui.search.SearchScreen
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
                    onItemClick = { id -> }
                )
            }
        }
    )
}