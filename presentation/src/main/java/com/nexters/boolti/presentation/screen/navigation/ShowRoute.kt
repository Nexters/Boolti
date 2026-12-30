package com.nexters.boolti.presentation.screen.navigation

import kotlinx.serialization.Serializable

sealed interface ShowRoute {
    @Serializable
    data class Detail(
        val showId: String,
        val source: String = "",
    ) : ShowRoute

    @Serializable
    data class Report(
        val showId: String?,
    ) : ShowRoute
}
