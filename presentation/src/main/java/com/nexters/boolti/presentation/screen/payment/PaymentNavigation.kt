package com.nexters.boolti.presentation.screen.payment

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.nexters.boolti.common.tracker.field.PaymentComplete
import com.nexters.boolti.common.tracker.field.Screen
import com.nexters.boolti.presentation.extension.navigateToHome
import com.nexters.boolti.presentation.screen.LocalNavController
import com.nexters.boolti.presentation.screen.navigation.MainRoute
import com.nexters.boolti.presentation.screen.navigation.ShowRoute
import com.nexters.boolti.presentation.screen.navigation.TicketDetailRoute

fun NavGraphBuilder.paymentCompleteScreen() {
    composable<MainRoute.PaymentComplete> { entry ->
        val navController = LocalNavController.current
        val route = entry.toRoute<MainRoute.PaymentComplete>()
        val showId = route.showId

        PaymentCompleteScreen(
            onClickHome = navController::navigateToHome,
            onClickClose = dropUnlessResumed {
                navController.popBackStack<ShowRoute.Detail>(inclusive = true)
                navController.navigate(ShowRoute.Detail(showId = showId, source = Screen.PaymentComplete.value))
            },
            navigateToReservation = { reservation ->
                navController.navigate(
                    MainRoute.ReservationDetail(
                        reservationId = reservation.id,
                        isGift = false,
                    )
                )
            },
            navigateToTicketDetail = { reservation ->
                if (entry.lifecycle.currentState == Lifecycle.State.RESUMED) {
                    navController.navigate(TicketDetailRoute(ticketId = reservation.id))
                }
            },
        )
    }
}
