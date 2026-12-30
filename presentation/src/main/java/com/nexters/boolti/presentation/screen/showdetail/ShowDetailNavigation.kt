package com.nexters.boolti.presentation.screen.showdetail

import android.content.Intent
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import com.nexters.boolti.common.tracker.field.Screen
import com.nexters.boolti.common.tracker.field.ShowDetail
import com.nexters.boolti.presentation.extension.navigateToHome
import com.nexters.boolti.presentation.screen.LocalNavController
import com.nexters.boolti.presentation.screen.navigation.MainRoute
import com.nexters.boolti.presentation.screen.navigation.ShowRoute
import com.nexters.boolti.presentation.util.logScreenView

fun NavGraphBuilder.showDetailScreen(
    modifier: Modifier = Modifier,
) {
    composable<ShowRoute.Detail>(
        deepLinks = listOf(
            navDeepLink {
                uriPattern = "https://preview.boolti.in/show/{showId}"
                action = Intent.ACTION_VIEW
            },
        ),
    ) { entry ->
        val navController = LocalNavController.current

        ShowDetailScreen(
            modifier = modifier,
            onBack = dropUnlessResumed { navController.popBackStack() },
            onClickHome = navController::navigateToHome,
            onTicketSelected = { showId, ticketId, ticketCount, isInviteTicket ->
                navController.navigate(
                    MainRoute.Ticketing(
                        showId = showId,
                        salesTicketId = ticketId,
                        ticketCount = ticketCount,
                        isInviteTicket = isInviteTicket,
                    )
                )
            },
            onGiftTicketSelected = { showId, ticketId, ticketCount ->
                navController.navigate(
                    MainRoute.Gift(
                        showId = showId,
                        salesTicketId = ticketId,
                        ticketCount = ticketCount,
                    )
                )
            },
            navigateToLogin = { navController.navigate(MainRoute.Login) },
            onDetailVisible = { entry.logScreenView() },
            navigateToReport = {
                val showId = entry.toRoute<ShowRoute.Detail>().showId
                navController.navigate(ShowRoute.Report(showId))
            },
            navigateToProfile = { userCode ->
                navController.navigate(MainRoute.Profile(userCode = userCode, source = Screen.ShowDetail.value))
            },
            navigateToPlace = { placeId ->
                navController.navigate(MainRoute.Place(placeId = placeId, source = Screen.ShowDetail.value))
            },
        )
    }
}
