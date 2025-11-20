package dev.prateekthakur.paperlite.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class AppRoute {
    @Serializable
    data object Home: AppRoute()
    @Serializable
    data class Document(val id: String? = null): AppRoute()
}