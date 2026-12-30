package com.nexters.boolti.presentation.screen

import android.content.Intent
import android.os.Bundle
import androidx.core.net.toUri
import androidx.lifecycle.ViewModelStore
import androidx.navigation.NavDeepLinkRequest
import androidx.navigation.NavHostController
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.composable
import androidx.navigation.createGraph
import androidx.navigation.toRoute
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.nexters.boolti.presentation.screen.navigation.MainRoute
import com.nexters.boolti.presentation.screen.navigation.ShowRoute
import com.nexters.boolti.presentation.screen.navigation.TicketDetailRoute
import com.nexters.boolti.presentation.screen.showdetail.showDetailScreen
import com.nexters.boolti.presentation.screen.ticket.detail.ticketDetailScreen
import com.nexters.boolti.presentation.util.screenName
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DetailNavigationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @Test
    fun ticketDeepLinkRestoresReservationId() = instrumentation.runOnMainSync {
        val nav = controller()
        nav.navigate(deepLink("https://app.boolti.in/tickets/456"))

        val restored = requireNotNull(controller(nav.saveState()).currentBackStackEntry)
        assertEquals("TicketDetail", restored.screenName())
        assertEquals(TicketDetailRoute("456"), restored.savedStateHandle.toRoute<TicketDetailRoute>())
    }

    @Test
    fun poppingAnotherTicketKeepsTheOriginalReservation() = instrumentation.runOnMainSync {
        val nav = controller()
        nav.navigate(TicketDetailRoute("first"))
        val first = requireNotNull(nav.currentBackStackEntry)
        nav.navigate(TicketDetailRoute("second"))
        val second = requireNotNull(nav.currentBackStackEntry)
        assertEquals("second", second.savedStateHandle.get<String>("ticketId"))

        nav.popBackStack()

        assertEquals(first, nav.currentBackStackEntry)
        assertEquals("first", first.savedStateHandle.get<String>("ticketId"))
    }

    @Test
    fun showDeepLinkRestoresIdWithDefaultSource() = instrumentation.runOnMainSync {
        val nav = controller()
        nav.navigate(deepLink("https://preview.boolti.in/show/123"))

        val restored = requireNotNull(controller(nav.saveState()).currentBackStackEntry)
        assertEquals("Detail", restored.screenName())
        assertEquals(ShowRoute.Detail("123"), restored.savedStateHandle.toRoute<ShowRoute.Detail>())
    }

    @Test
    fun closingGiftReturnsToTheSameShowWithSource() = instrumentation.runOnMainSync {
        val nav = controller()
        val show = ShowRoute.Detail("123", source = "ticket")
        nav.navigate(show)
        nav.navigate(MainRoute.GiftComplete("gift"))
        val restored = controller(nav.saveState())

        restored.popBackStack<ShowRoute.Detail>(inclusive = false)

        assertEquals(show, restored.currentBackStackEntry?.savedStateHandle?.toRoute<ShowRoute.Detail>())
    }

    private fun deepLink(url: String) = NavDeepLinkRequest.Builder.fromUri(url.toUri())
        .setAction(Intent.ACTION_VIEW)
        .build()

    private fun controller(savedState: Bundle? = null) =
        NavHostController(instrumentation.targetContext).apply {
            navigatorProvider.addNavigator(ComposeNavigator())
            setViewModelStore(ViewModelStore())
            restoreState(savedState)
            graph = createGraph(startDestination = MainRoute.Home) {
                composable<MainRoute.Home> {}
                ticketDetailScreen()
                showDetailScreen()
                composable<MainRoute.GiftComplete> {}
            }
        }
}
