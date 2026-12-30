package com.nexters.boolti.presentation.screen

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.lifecycle.Lifecycle
import androidx.test.espresso.Espresso.pressBack
import androidx.test.platform.app.InstrumentationRegistry
import com.nexters.boolti.domain.model.TicketGroup
import com.nexters.boolti.presentation.R
import com.nexters.boolti.presentation.component.FullScreenPagerDialog
import com.nexters.boolti.presentation.screen.showdetail.ShowImagesScreen
import com.nexters.boolti.presentation.screen.ticket.detail.TicketDetailContent
import com.nexters.boolti.presentation.screen.ticket.detail.TicketDetailUiState
import com.nexters.boolti.presentation.theme.BooltiTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime

class DetailFullScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val tickets = listOf("first", "second", "third").map { id ->
        TicketGroup.Ticket(csTicketId = id, entryCode = "test-$id", showDate = LocalDateTime.MAX)
    }

    @Test
    fun qrOpensAtTappedTicketAndBackKeepsDetailSelection() {
        val events = mutableListOf<String>()
        compose.setContent { TicketDetail(tickets, events::add) }
        compose.onNodeWithText("first").performTouchInput { swipeLeft() }
        compose.onNodeWithText("second").performClick()
        dialogTicket("second").assertIsDisplayed()
        compose.onNode(isDialog()).performTouchInput { swipeRight() }
        dialogTicket("first").assertIsDisplayed()

        pressBack()

        compose.onNode(isDialog()).assertDoesNotExist()
        compose.onNodeWithText("second").assertIsDisplayed().performClick()
        dialogTicket("second").assertIsDisplayed()
        compose.onNodeWithContentDescription(context.getString(R.string.description_close_button)).performClick()
        compose.onNode(isDialog()).assertDoesNotExist()
        assertEquals(listOf("detail", "open", "detail", "open", "detail"), events)
    }

    @Test
    fun restoredQrWaitsForDataAndUsesValidPageWhenListShrinks() {
        val restoration = StateRestorationTester(compose)
        var restoring = false
        var list by mutableStateOf(tickets)
        restoration.setContent {
            TicketDetail(list.takeUnless { restoring })
        }
        compose.onNodeWithText("first").performClick()
        compose.onNode(isDialog()).performTouchInput { swipeLeft() }
        dialogTicket("second").assertIsDisplayed()
        restoring = true
        restoration.emulateSavedInstanceStateRestore()
        compose.onNode(isDialog()).assertIsDisplayed()
        restoring = false
        list = tickets.take(2)
        dialogTicket("second").assertIsDisplayed()

        list = tickets.take(1)

        dialogTicket("first").assertIsDisplayed()
    }

    @Test
    fun backDuringQrRestoreCancelsOnlyTheQrAndKeepsTheSelectedTicket() {
        val restoration = StateRestorationTester(compose)
        val events = mutableListOf<String>()
        var loading = false
        var list by mutableStateOf(tickets)
        restoration.setContent {
            BackHandler { events.add("exit") }
            TicketDetail(list.takeUnless { loading }, events::add)
        }
        compose.onNodeWithText("first").performTouchInput { swipeLeft() }
        compose.onNodeWithText("second").performClick()
        dialogTicket("second").assertIsDisplayed()
        loading = true
        restoration.emulateSavedInstanceStateRestore()
        compose.onNode(isDialog()).assertIsDisplayed()

        pressBack()
        compose.onNode(isDialog()).assertDoesNotExist()
        loading = false
        list = tickets.take(2)
        compose.onNodeWithText("second").assertIsDisplayed()
        compose.onNode(isDialog()).assertDoesNotExist()
        assertEquals(listOf("detail", "open", "detail"), events)

        pressBack()
        compose.runOnIdle { assertEquals(listOf("detail", "open", "detail", "exit"), events) }
    }

    @Test
    fun restoredQrRecordsOnlyTheVisibleScreenUntilDismissed() {
        val restoration = StateRestorationTester(compose)
        val events = mutableListOf<String>()
        restoration.setContent { TicketDetail(tickets, events::add) }
        compose.onNodeWithText("first").performClick()
        dialogTicket("first").assertIsDisplayed()

        restoration.emulateSavedInstanceStateRestore()
        dialogTicket("first").assertIsDisplayed()
        assertEquals(listOf("detail", "open", "open"), events)
        pressBack()
        compose.onNode(isDialog()).assertDoesNotExist()
        assertEquals(listOf("detail", "open", "open", "detail"), events)
    }

    @Test
    fun emptyResultEndsQrRestoreEvenIfTicketsArriveOnRetry() {
        val restoration = StateRestorationTester(compose)
        val events = mutableListOf<String>()
        var restoring = false
        var response by mutableStateOf<List<TicketGroup.Ticket>?>(null)
        restoration.setContent { TicketDetail(if (restoring) response else tickets, events::add) }
        compose.onNodeWithText("first").performClick()
        dialogTicket("first").assertIsDisplayed()
        restoring = true
        restoration.emulateSavedInstanceStateRestore()
        compose.onNode(isDialog()).assertIsDisplayed()

        response = emptyList()
        compose.onNode(isDialog()).assertDoesNotExist()
        response = tickets
        compose.onNodeWithText("first").assertIsDisplayed()
        compose.onNode(isDialog()).assertDoesNotExist()
        assertEquals(listOf("detail", "open", "detail"), events)
    }

    @Test
    fun failedImageLoadReturnsToDetailOnlyOnceAndDoesNotReopenOnRetry() {
        val events = mutableListOf<String>()
        var images by mutableStateOf<List<String>?>(null)
        compose.setContent { Images(images, events::add) }
        compose.onNode(isDialog()).assertIsDisplayed()

        images = emptyList()
        compose.onNode(isDialog()).assertDoesNotExist()
        images = listOf("file:///first")
        compose.onNode(isDialog()).assertDoesNotExist()
        assertEquals(listOf("detail"), events)
    }

    @Test
    fun returningFromBackgroundKeepsTheOpenQrAndItsPage() {
        compose.setContent { TicketDetail(tickets) }
        compose.onNodeWithText("first").performClick()
        compose.onNode(isDialog()).performTouchInput { swipeLeft() }
        dialogTicket("second").assertIsDisplayed()

        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)

        dialogTicket("second").assertIsDisplayed()
        compose.onNodeWithContentDescription(context.getString(R.string.description_close_button))
            .assertIsDisplayed().performClick()
        compose.onNodeWithText("first").assertIsDisplayed()
    }

    @Test
    fun repeatedTapAndStatusChangesKeepOnlyOneQrOpen() {
        var list by mutableStateOf(tickets)
        val events = mutableListOf<String>()
        compose.setContent { TicketDetail(list, events::add) }
        compose.onNodeWithText("first").performTouchInput { doubleClick() }
        dialogTicket("first").assertIsDisplayed()

        list = listOf(tickets.first().copy(usedAt = LocalDateTime.MIN))
        dialogTicket(context.getString(R.string.ticket_used_state)).assertIsDisplayed()
        list = listOf(tickets.first().copy(showDate = LocalDateTime.MIN))
        dialogTicket(context.getString(R.string.ticket_show_finished_state)).assertIsDisplayed()

        pressBack()
        compose.onNode(isDialog()).assertDoesNotExist()
        assertEquals(listOf("detail", "open", "detail"), events)
    }

    @Test
    fun imagesWaitForDataAndClampTheStartingPage() {
        val restoration = StateRestorationTester(compose)
        var images by mutableStateOf<List<String>?>(null)
        val events = mutableListOf<String>()
        lateinit var pager: PagerState
        restoration.setContent {
            Images(images, events::add) { pager = it }
        }
        compose.onNode(isDialog()).assertIsDisplayed()
        compose.runOnIdle { assertEquals(emptyList<String>(), events) }
        images = listOf("file:///first", "file:///second")
        compose.onNode(isDialog()).assertIsDisplayed()
        compose.runOnIdle { assertEquals(1, pager.currentPage) }
        compose.onNode(isDialog()).performTouchInput { swipeRight() }
        compose.runOnIdle { assertEquals(0, pager.currentPage) }
        restoration.emulateSavedInstanceStateRestore()
        compose.runOnIdle {
            assertEquals(0, pager.currentPage)
            assertEquals(listOf("images", "images"), events)
        }
        pressBack()
        compose.onNode(isDialog()).assertDoesNotExist()
        assertEquals(listOf("images", "images", "detail"), events)
    }

    @Test
    fun backWhileRestoringImagesPreventsReopeningAfterResponse() {
        val restoration = StateRestorationTester(compose)
        val events = mutableListOf<String>()
        var loading = false
        var images by mutableStateOf(listOf("file:///first"))
        restoration.setContent {
            BackHandler { events.add("exit") }
            Images(images.takeUnless { loading }, events::add)
        }
        compose.onNode(isDialog()).assertIsDisplayed()
        loading = true
        restoration.emulateSavedInstanceStateRestore()
        compose.onNode(isDialog()).assertIsDisplayed()

        pressBack()
        compose.onNode(isDialog()).assertDoesNotExist()
        loading = false
        images = images + "file:///second"
        compose.onNode(isDialog()).assertDoesNotExist()
        assertEquals(listOf("images", "detail"), events)
    }

    @Composable
    private fun Images(
        images: List<String>?,
        record: (String) -> Unit,
        onPager: (PagerState) -> Unit = {},
    ) {
        BooltiTheme {
            var page by rememberSaveable { mutableStateOf<Int?>(4) }
            val close = { page = null }
            FullScreenPagerDialog(
                initialPage = page,
                pageCount = images.orEmpty().size,
                isLoading = images == null,
                onClose = close,
                onDetailVisible = { record("detail") },
                onFullScreenVisible = { record("images") },
            ) {
                onPager(it)
                ShowImagesScreen(images.orEmpty(), it, close)
            }
        }
    }

    @Composable
    private fun TicketDetail(list: List<TicketGroup.Ticket>?, record: (String) -> Unit = {}) {
        BooltiTheme {
            TicketDetailContent(
                uiState = TicketDetailUiState(
                    ticketGroup = TicketGroup(tickets = list.orEmpty()),
                    isTicketLoading = list == null,
                ),
                onQrOpened = { record("open") },
                onDetailVisible = { record("detail") },
                onEnterCode = {},
                onRefundGift = {},
                navigateToShowDetail = {},
                navigateToPreQuestionEdit = {},
            )
        }
    }

    private fun dialogTicket(id: String) = compose.onNode(hasText(id) and hasAnyAncestor(isDialog()))
}
