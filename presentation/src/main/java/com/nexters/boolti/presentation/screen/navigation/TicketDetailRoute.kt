package com.nexters.boolti.presentation.screen.navigation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("TicketDetail") // 기존 화면 분석 이름 유지
data class TicketDetailRoute(
    val ticketId: String,
)
