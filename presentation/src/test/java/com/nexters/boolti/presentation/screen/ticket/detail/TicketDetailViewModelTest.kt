package com.nexters.boolti.presentation.screen.ticket.detail

import androidx.lifecycle.SavedStateHandle
import com.nexters.boolti.domain.model.TicketGroup
import com.nexters.boolti.domain.model.TicketState
import com.nexters.boolti.domain.repository.TicketRepository
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.io.IOException
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class TicketDetailViewModelTest : DescribeSpec({
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val ticket = TicketGroup.Ticket(ticketId = "ticket", showDate = LocalDateTime.MAX)
    val group = TicketGroup(reservationId = "reservation", tickets = listOf(ticket))

    it("복원한 ticketId를 예약 번호로 사용해 해당 예약의 티켓을 불러온다") {
        val repository = mockk<TicketRepository> {
            every { getTicket("reservation") } returns flowOf(group)
        }

        createViewModel(repository).uiState.value.ticketGroup shouldBe group
    }

    it("티켓 응답이 오기 전까지만 복원을 기다린다") {
        val response = CompletableDeferred<TicketGroup>()
        val repository = mockk<TicketRepository> {
            every { getTicket("reservation") } returns flow { emit(response.await()) }
        }
        val viewModel = createViewModel(repository)
        viewModel.uiState.value.isTicketLoading shouldBe true

        response.complete(group.copy(tickets = emptyList()))

        viewModel.uiState.value.isTicketLoading shouldBe false
    }

    it("응답 본문이 없으면 복원 대기를 끝낸다") {
        val repository = mockk<TicketRepository> {
            every { getTicket("reservation") } returns emptyFlow()
        }

        createViewModel(repository).uiState.value.isTicketLoading shouldBe false
    }

    it("첫 조회가 실패하면 복원 대기를 끝낸다") {
        val repository = mockk<TicketRepository> {
            every { getTicket("reservation") } returns flow { throw IOException() }
        }

        createViewModel(repository).uiState.value.isTicketLoading shouldBe false
    }

    it("입장 성공 후 다시 조회한 사용 상태를 표시한다") {
        val used = ticket.copy(usedAt = LocalDateTime.MIN)
        val repository = mockk<TicketRepository> {
            every { getTicket("reservation") } returnsMany listOf(
                flowOf(group),
                flowOf(group.copy(tickets = listOf(used))),
            )
            coEvery { requestEntrance(any()) } returns flowOf(true)
        }
        val viewModel = createViewModel(repository)
        viewModel.uiState.value.ticketGroup.tickets.single().ticketState shouldBe TicketState.Ready

        viewModel.requestEntrance("1234")

        viewModel.uiState.value.ticketGroup.tickets.single().ticketState shouldBe TicketState.Used
    }

    it("새로고침 중 네트워크가 끊겨도 이미 받은 티켓을 유지한다") {
        val repository = mockk<TicketRepository> {
            every { getTicket("reservation") } returnsMany listOf(
                flowOf(group),
                flow { throw IOException() },
            )
        }
        val viewModel = createViewModel(repository)

        viewModel.refresh()

        viewModel.uiState.value.ticketGroup shouldBe group
    }
})

private fun createViewModel(repository: TicketRepository) = TicketDetailViewModel(
    savedStateHandle = SavedStateHandle(mapOf("ticketId" to "reservation")),
    repository = repository,
    giftRepository = mockk(),
    reservationRepository = mockk { every { getPreQuestionAnswers("reservation") } returns emptyFlow() },
    getRefundPolicyUseCase = mockk { every { this@mockk.invoke() } returns emptyFlow() },
)
