package com.nexters.boolti.presentation.screen.ticket.detail

import android.content.Intent
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import coil.compose.AsyncImage
import com.nexters.boolti.common.tracker.field.Screen
import com.nexters.boolti.common.tracker.field.Ticket
import com.nexters.boolti.domain.model.PreQuestionAnswer
import com.nexters.boolti.domain.model.TicketGroup
import com.nexters.boolti.domain.model.TicketState
import com.nexters.boolti.presentation.R
import com.nexters.boolti.presentation.component.BTDialog
import com.nexters.boolti.presentation.component.BtBackAppBar
import com.nexters.boolti.presentation.component.DottedDivider
import com.nexters.boolti.presentation.component.FullScreenPagerDialog
import com.nexters.boolti.presentation.component.InstagramIndicator
import com.nexters.boolti.presentation.component.MainButton
import com.nexters.boolti.presentation.component.MainButtonDefaults
import com.nexters.boolti.presentation.component.PreQuestionAnswerItem
import com.nexters.boolti.presentation.component.ShowInquiry
import com.nexters.boolti.presentation.extension.OnResume
import com.nexters.boolti.presentation.extension.toPx
import com.nexters.boolti.presentation.screen.LocalNavController
import com.nexters.boolti.presentation.screen.LocalSnackbarController
import com.nexters.boolti.presentation.screen.navigation.MainRoute
import com.nexters.boolti.presentation.screen.navigation.ShowRoute
import com.nexters.boolti.presentation.screen.navigation.TicketDetailRoute
import com.nexters.boolti.presentation.screen.qr.QrCoverView
import com.nexters.boolti.presentation.screen.qr.QrFullScreen
import com.nexters.boolti.presentation.theme.BooltiTheme
import com.nexters.boolti.presentation.theme.Grey10
import com.nexters.boolti.presentation.theme.Grey15
import com.nexters.boolti.presentation.theme.Grey30
import com.nexters.boolti.presentation.theme.Grey50
import com.nexters.boolti.presentation.theme.Grey60
import com.nexters.boolti.presentation.theme.Grey70
import com.nexters.boolti.presentation.theme.Grey80
import com.nexters.boolti.presentation.theme.Grey95
import com.nexters.boolti.presentation.theme.marginHorizontal
import com.nexters.boolti.presentation.util.TicketShape
import com.nexters.boolti.presentation.util.UrlParser
import com.nexters.boolti.presentation.util.asyncImageBlurModel
import com.nexters.boolti.presentation.util.logScreenView
import com.nexters.boolti.presentation.util.rememberQrBitmapPainter
import kotlinx.collections.immutable.ImmutableList

fun NavGraphBuilder.ticketDetailScreen(
    modifier: Modifier = Modifier,
) {
    composable<TicketDetailRoute>(
        deepLinks = listOf(
            navDeepLink {
                uriPattern = "https://app.boolti.in/tickets/{ticketId}"
                action = Intent.ACTION_VIEW
            },
        ),
    ) { entry ->
        val navController = LocalNavController.current
        TicketDetailScreen(
            modifier = modifier,
            onBackClicked = navController::popBackStack,
            onQrClosed = { entry.logScreenView() },
            navigateToShowDetail = { navController.navigate(ShowRoute.Detail(showId = it, source = Screen.Ticket.value)) },
            navigateToPreQuestionEdit = { reservationId ->
                navController.navigate(MainRoute.PreQuestionEdit(reservationId = reservationId))
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TicketDetailScreen(
    modifier: Modifier = Modifier,
    viewModel: TicketDetailViewModel = hiltViewModel(),
    onBackClicked: () -> Unit,
    onQrClosed: () -> Unit,
    navigateToShowDetail: (showId: String) -> Unit,
    navigateToPreQuestionEdit: (reservationId: String) -> Unit = {},
) {
    var showEnterCodeDialog by remember { mutableStateOf(false) }
    var showTicketNotFoundDialog by remember { mutableStateOf(false) }
    var showRefundGiftTicket by rememberSaveable { mutableStateOf(false) }

    val snackbarHostController = LocalSnackbarController.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val managerCodeState by viewModel.managerCodeState.collectAsStateWithLifecycle()
    var isRefreshing by remember { mutableStateOf(false) }

    val entranceSuccessMsg = stringResource(R.string.message_ticket_validated)
    val failedToRefundMsg = stringResource(R.string.refund_failed_to_registered_gift)
    val networkErrorMsg = stringResource(R.string.error_network)
    val giftRefundedString = stringResource(R.string.refund_complete_ticket_refund)
    LaunchedEffect(viewModel.event) {
        viewModel.event.collect {
            when (it) {
                TicketDetailEvent.ManagerCodeValid -> snackbarHostController.showMessage(
                    entranceSuccessMsg
                )

                TicketDetailEvent.OnRefresh -> showEnterCodeDialog = false
                TicketDetailEvent.NotFound -> showTicketNotFoundDialog = true
                TicketDetailEvent.FailedToRefund -> snackbarHostController.showMessage(
                    failedToRefundMsg
                )

                TicketDetailEvent.NetworkError -> snackbarHostController.showMessage(networkErrorMsg)
                TicketDetailEvent.GiftRefunded -> {
                    snackbarHostController.showMessage(giftRefundedString)
                    onBackClicked()
                }
            }
        }
    }

    OnResume { viewModel.refreshPreQuestionAnswers() }

    Scaffold(
        modifier = modifier.navigationBarsPadding(),
        topBar = {
            BtBackAppBar(
                title = stringResource(R.string.ticket_detail_title),
                onClickBack = dropUnlessResumed { onBackClicked() },
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            isRefreshing = isRefreshing,
            onRefresh = {
                isRefreshing = true
                viewModel.refresh().invokeOnCompletion {
                    isRefreshing = false
                }
            },
        ) {
            TicketDetailContent(
                uiState = uiState,
                onQrOpened = { logScreenView("Qr") },
                onQrClosed = onQrClosed,
                onEnterCode = { showEnterCodeDialog = true },
                onRefundGift = { showRefundGiftTicket = true },
                navigateToShowDetail = navigateToShowDetail,
                navigateToPreQuestionEdit = navigateToPreQuestionEdit,
            )
        }
    }

    if (showEnterCodeDialog) {
        ManagerCodeDialog(
            managerCode = managerCodeState.code,
            onManagerCodeChanged = viewModel::setManagerCode,
            error = managerCodeState.error,
            onDismiss = { showEnterCodeDialog = false },
            onClickConfirm = { viewModel.requestEntrance(it) }
        )
    }

    if (showTicketNotFoundDialog) {
        BTDialog(
            enableDismiss = false,
            showCloseButton = false,
            onClickPositiveButton = {
                showTicketNotFoundDialog = false
                onBackClicked()
            },
        ) {
            Text(
                text = stringResource(R.string.error_ticket_not_found),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (showRefundGiftTicket) {
        BTDialog(
            enableDismiss = false,
            positiveButtonLabel = stringResource(R.string.cancel_registered_gift_button),
            onClickPositiveButton = {
                viewModel.refundGiftTicket()
                showRefundGiftTicket = false
            },
            onDismiss = {
                showRefundGiftTicket = false
            }
        ) {
            Text(
                text = stringResource(R.string.refund_registered_ticket_dialog),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun TicketDetailContent(
    uiState: TicketDetailUiState,
    onQrOpened: () -> Unit,
    onQrClosed: () -> Unit,
    onEnterCode: () -> Unit,
    onRefundGift: () -> Unit,
    navigateToShowDetail: (String) -> Unit,
    navigateToPreQuestionEdit: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ticketGroup = uiState.ticketGroup
    var qrPage by rememberSaveable { mutableStateOf<Int?>(null) }
    qrPage?.let { initialPage ->
        val closeQr = {
            if (qrPage != null) {
                qrPage = null
                onQrClosed()
            }
        }
        FullScreenPagerDialog(
            initialPage = initialPage,
            pageCount = ticketGroup.tickets.size,
            onClose = closeQr,
        ) { qrPager ->
            LaunchedEffect(Unit) { onQrOpened() }
            QrFullScreen(
                ticketName = ticketGroup.ticketName,
                tickets = ticketGroup.tickets,
                pagerState = qrPager,
                onClose = closeQr,
            )
        }
    }

    TicketDetailBody(
        modifier = modifier,
        uiState = uiState,
        onClickQr = { page -> if (qrPage == null) qrPage = page },
        onEnterCode = onEnterCode,
        onRefundGift = onRefundGift,
        navigateToShowDetail = navigateToShowDetail,
        navigateToPreQuestionEdit = navigateToPreQuestionEdit,
    )
}

@Composable
private fun TicketDetailBody(
    uiState: TicketDetailUiState,
    onClickQr: (Int) -> Unit,
    onEnterCode: () -> Unit,
    onRefundGift: () -> Unit,
    navigateToShowDetail: (String) -> Unit,
    navigateToPreQuestionEdit: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val snackbarHostController = LocalSnackbarController.current
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    var ticketSectionHeightUntilTicketInfo by remember { mutableFloatStateOf(0f) }
    val ticketGroup = uiState.ticketGroup
    val pagerState = rememberPagerState { ticketGroup.tickets.size }
    val currentTicket = ticketGroup.tickets.getOrNull(pagerState.currentPage)

    Column(
        modifier = modifier
            .padding(horizontal = 29.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val ticketShape = TicketShape(
            circleRadius = 10.dp.toPx(),
            cornerRadius = 8.dp.toPx(),
            bottomAreaHeight = ticketSectionHeightUntilTicketInfo,
        )
        Box(
            modifier = Modifier
                .padding(top = 16.dp)
                .clip(ticketShape)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            White.copy(.5f),
                            White.copy(.2f)
                        )
                    ),
                    shape = ticketShape,
                ),
        ) {
            // 배경 블러된 이미지
            Box(contentAlignment = Alignment.BottomCenter) {
                AsyncImage(
                    model = asyncImageBlurModel(context, ticketGroup.poster),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(317 / 570f)
                        .alpha(.8f),
                    contentScale = ContentScale.Crop,
                    contentDescription = null,
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(317 / 125f)
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Black.copy(alpha = 0f),
                                    Black
                                )
                            ),
                        )
                )
            }
            Column(
                modifier = Modifier
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xCCC5CACD),
                                Grey95.copy(alpha = .8f)
                            ),
                        ),
                        shape = ticketShape,
                    )
            ) {
                Title(showName = ticketGroup.showName)

                if (ticketGroup.tickets.isNotEmpty()) {
                    QrCodes(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp)
                            .padding(horizontal = marginHorizontal),
                        ticketGroup = ticketGroup,
                        pagerState = pagerState,
                        onClickQr = onClickQr,
                    )
                }

                DottedDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 28.dp)
                        .padding(horizontal = marginHorizontal),
                    color = White.copy(alpha = 0.3f),
                    thickness = 2.dp
                )

                Column(
                    modifier = Modifier
                        .onGloballyPositioned { coordinates ->
                            ticketSectionHeightUntilTicketInfo =
                                coordinates.size.height.toFloat()
                        }
                ) {
                    Notice(notice = ticketGroup.ticketNotice)

                    val copySuccessMessage =
                        stringResource(id = R.string.ticketing_address_copied_message)
                    Inquiry(
                        hostName = ticketGroup.hostName,
                        hostPhoneNumber = ticketGroup.hostPhoneNumber,
                        onClickCopyPlace = {
                            clipboardManager.setText(AnnotatedString(ticketGroup.streetAddress))
                            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
                                snackbarHostController.showMessage(copySuccessMessage)
                            }
                        },
                        onClickNavigateToShowDetail = {
                            navigateToShowDetail(ticketGroup.showId)
                        }
                    )
                }
            }
            // 티켓 좌상단 꼭지점 그라데이션
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(105.dp)
                    .alpha(.45f)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(White, White.copy(alpha = 0f)),
                            end = Offset(50f, 50f),
                        )
                    ),
            )
        }

        PreQuestionSection(
            answers = uiState.preQuestionAnswers,
            canEdit = uiState.canEditPreQuestion,
            onNavigateToEdit = {
                navigateToPreQuestionEdit(ticketGroup.reservationId)
            },
        )

        RefundPolicySection(uiState.refundPolicy)

        if (
            currentTicket?.ticketState == TicketState.Ready &&
            uiState.isShowDate
        ) {
            Text(
                modifier = Modifier
                    .clickable(onClick = onEnterCode),
                text = stringResource(R.string.input_enter_code_button),
                style = MaterialTheme.typography.bodySmall,
                color = Grey50,
                textDecoration = TextDecoration.Underline,
            )
        }

        if (uiState.isRefundableGift) {
            Text(
                modifier = Modifier
                    .clickable(onClick = onRefundGift),
                text = stringResource(R.string.cancel_registered_gift_button),
                style = MaterialTheme.typography.bodySmall,
                color = Grey50,
                textDecoration = TextDecoration.Underline,
            )
        }

        Spacer(Modifier.size(32.dp))
    }
}

@Composable
private fun Title(showName: String = "") {
    Row(
        modifier = Modifier
            .background(White.copy(alpha = 0.3f))
            .alpha(0.65f)
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = showName,
            style = MaterialTheme.typography.titleSmall,
            color = Grey80,
        )
        Image(
            modifier = Modifier
                .padding(end = 4.dp)
                .size(22.dp),
            painter = painterResource(R.drawable.ic_logo),
            colorFilter = ColorFilter.tint(Grey80),
            contentDescription = null,
        )
    }
}

@Composable
private fun QrCodes(
    modifier: Modifier = Modifier,
    ticketGroup: TicketGroup,
    pagerState: PagerState,
    onClickQr: (Int) -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalPager(
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(0.75f)
                .clip(RoundedCornerShape(8.dp))
                .background(White),
            state = pagerState,
            userScrollEnabled = pagerState.pageCount > 1,
            pageSpacing = 8.dp,
        ) { i ->
            val ticket = ticketGroup.tickets[i]
            QrCode(
                modifier = Modifier.clickable(onClick = dropUnlessResumed { onClickQr(i) }),
                ticketName = ticketGroup.ticketName,
                qrCode = ticket.entryCode,
                csTicketId = ticket.csTicketId,
                ticketState = ticket.ticketState,
            )
        }
        if (ticketGroup.tickets.size > 1) {
            InstagramIndicator(
                modifier = Modifier.padding(top = 16.dp),
                pagerState = pagerState,
            )
        }
    }
}

@Composable
private fun QrCode(
    ticketName: String,
    qrCode: String,
    csTicketId: String,
    ticketState: TicketState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(Grey10)
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                text = ticketName,
                color = Grey70,
                style = MaterialTheme.typography.titleMedium,
            )
            Box(
                modifier = Modifier
                    .height(IntrinsicSize.Max)
                    .width(IntrinsicSize.Max),
            ) {
                Image(
                    modifier = Modifier.padding(top = 16.dp),
                    painter = rememberQrBitmapPainter(qrCode, size = 178.dp),
                    contentDescription = stringResource(R.string.description_qr),
                )
                when (ticketState) {
                    TicketState.Used -> QrCoverView(
                        MaterialTheme.colorScheme.primary,
                        stringResource(R.string.ticket_used_state),
                    )

                    TicketState.Finished -> QrCoverView(
                        Grey60,
                        stringResource(R.string.ticket_show_finished_state),
                    )

                    TicketState.Ready -> Unit
                }
            }
            Text(
                modifier = Modifier
                    .padding(top = 16.dp),
                text = csTicketId,
                style = MaterialTheme.typography.bodySmall,
                color = Grey70,
            )
        }
    }
}

@Composable
private fun Notice(notice: String) {
    Column(
        modifier = Modifier
            .padding(horizontal = marginHorizontal)
            .padding(top = 36.dp, bottom = 20.dp)
            .fillMaxWidth(),
    ) {
        val uriHandler = LocalUriHandler.current
        val urlParser = remember(notice) { UrlParser(notice) }

        Text(
            text = stringResource(R.string.ticket_notice_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ClickableText(
            modifier = Modifier.padding(top = 12.dp),
            text = urlParser.annotatedString,
            style = MaterialTheme.typography.bodySmall.copy(color = Grey30),
        ) { offset ->
            val urlOffset = urlParser.urlOffsets.find { (start, end) -> offset in start..<end }
            if (urlOffset == null) return@ClickableText
            val (start, end) = urlOffset
            val url = notice.substring(start, end)

            uriHandler.openUri(url)
        }
    }
}

@Composable
private fun Inquiry(
    hostName: String,
    hostPhoneNumber: String,
    onClickCopyPlace: () -> Unit,
    onClickNavigateToShowDetail: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = marginHorizontal)
            .padding(top = 16.dp, bottom = 20.dp)
            .fillMaxWidth(),
    ) {
        Text(
            text = stringResource(R.string.ticket_show_inquiry_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        ShowInquiry(
            modifier = Modifier.padding(top = 12.dp, bottom = 20.dp),
            hostName = hostName,
            hostNumber = hostPhoneNumber
        )
        Row(
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            TextButton(
                modifier = Modifier.weight(1f),
                onClick = onClickCopyPlace,
                colors = ButtonDefaults.textButtonColors(
                    containerColor = Grey70,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                contentPadding = PaddingValues(vertical = 13.dp),
                shape = RoundedCornerShape(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.copy_show_place_button),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            TextButton(
                modifier = Modifier.weight(1f),
                onClick = onClickNavigateToShowDetail,
                colors = ButtonDefaults.textButtonColors(
                    containerColor = Grey15,
                    contentColor = MaterialTheme.colorScheme.surface,
                ),
                contentPadding = PaddingValues(vertical = 13.dp),
                shape = RoundedCornerShape(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.navigate_to_show_button),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun PreQuestionSection(
    answers: ImmutableList<PreQuestionAnswer>,
    canEdit: Boolean,
    onNavigateToEdit: () -> Unit,
) {
    if (answers.isEmpty()) return

    val hasAnswers = answers.any { it.answer.isNotBlank() }

    Section(
        title = stringResource(R.string.pre_questions_label),
        defaultExpanded = false,
    ) {
        answers.forEachIndexed { index, answer ->
            if (index > 0) {
                Spacer(modifier = Modifier.height(16.dp))
            }
            PreQuestionAnswerItem(answer = answer)
        }

        if (canEdit) {
            MainButton(
                modifier = Modifier
                    .padding(top = 20.dp)
                    .fillMaxWidth(),
                label = stringResource(
                    if (hasAnswers) R.string.pre_question_edit_button
                    else R.string.pre_question_create_button,
                ),
                colors = MainButtonDefaults.buttonColors(
                    containerColor = if (hasAnswers) Grey70 else MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                onClick = onNavigateToEdit,
            )
        }
    }
}

@Composable
private fun RefundPolicySection(refundPolicy: List<String>) {
    Section(
        title = stringResource(R.string.refund_policy_label),
        defaultExpanded = false,
    ) {
        refundPolicy.forEachIndexed { index, policy ->
            if (index > 0) Spacer(modifier = Modifier.size(6.dp))
            Row {
                Text(
                    text = stringResource(R.string.bullet),
                    style = MaterialTheme.typography.bodySmall,
                    color = Grey50,
                )
                Text(
                    text = policy,
                    style = MaterialTheme.typography.bodySmall,
                    color = Grey50,
                    lineHeight = 22.sp,
                )
            }
        }
    }
}

@Composable
private fun Section(
    modifier: Modifier = Modifier,
    title: String,
    defaultExpanded: Boolean = true,
    content: @Composable () -> Unit,
) {
    var expanded by remember { mutableStateOf(defaultExpanded) }
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 0F else 180F,
        animationSpec = tween(),
        label = "expandIconRotation"
    )

    Column(
        modifier
            .fillMaxWidth()
            .border(1.dp, color = White.copy(alpha = .15f), shape = RoundedCornerShape(8.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionTitle(title)
            Icon(
                modifier = Modifier
                    .clip(CircleShape)
                    .rotate(rotation),
                painter = painterResource(R.drawable.ic_expand_24),
                tint = Grey50,
                contentDescription = null,
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge)
}

@Preview
@Composable
private fun TicketDetailPreview() {
    BooltiTheme {
        Surface {
            TicketDetailContent(
                uiState = TicketDetailUiState(),
                onQrOpened = {},
                onQrClosed = {},
                onEnterCode = {},
                onRefundGift = {},
                navigateToShowDetail = {},
                navigateToPreQuestionEdit = {},
            )
        }
    }
}
