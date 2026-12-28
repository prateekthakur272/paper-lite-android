package io.github.prateekthakur272.paperlite.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class AppRoute {
    @Serializable
    data object Home : AppRoute()
    @Serializable
    data object Reminders : AppRoute()
    @Serializable
    data object Settings : AppRoute()
    @Serializable
    data object Licenses : AppRoute()
    @Serializable
    data class Document(val id: String? = null) : AppRoute()
}