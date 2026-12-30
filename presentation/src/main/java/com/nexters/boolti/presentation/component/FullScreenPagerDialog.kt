package com.nexters.boolti.presentation.component

import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
internal fun FullScreenPagerDialog(
    initialPage: Int,
    pageCount: Int,
    onClose: () -> Unit,
    content: @Composable (PagerState) -> Unit,
) {
    // 복원 시 목록이 늦게 도착해도 저장된 페이지를 먼저 읽고, 실제 배치는 로드 후에 한다.
    val pagerState = rememberPagerState(initialPage.coerceAtLeast(0)) { pageCount }
    if (pageCount > 0) {
        Dialog(
            onDismissRequest = onClose,
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            ),
        ) {
            content(pagerState)
        }
    }
}
