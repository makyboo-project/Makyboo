package com.projekt.makyboo.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
interface Route : NavKey {

    @Serializable
    data object Home : Route

    @Serializable
    data object Search : Route

}