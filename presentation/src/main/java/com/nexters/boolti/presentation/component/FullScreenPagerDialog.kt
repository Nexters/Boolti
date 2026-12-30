package com.nexters.boolti.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
internal fun FullScreenPagerDialog(
    initialPage: Int?,
    pageCount: Int,
    isLoading: Boolean,
    onClose: () -> Unit,
    onDetailVisible: () -> Unit,
    onFullScreenVisible: (Int) -> Unit,
    content: @Composable (PagerState) -> Unit,
) {
    when {
        initialPage == null -> LaunchedEffect(Unit) { onDetailVisible() }
        pageCount == 0 && !isLoading -> LaunchedEffect(Unit) { onClose() }
        else -> {
            // 목록을 기다리는 동안에도 저장된 위치를 읽고 첫 뒤로가기는 이 창에서 처리한다.
            val pagerState = rememberPagerState(initialPage.coerceAtLeast(0)) { pageCount }
            Dialog(
                onDismissRequest = onClose,
                properties = DialogProperties(
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false,
                ),
            ) {
                if (pageCount > 0) {
                    LaunchedEffect(Unit) { onFullScreenVisible(initialPage) }
                    content(pagerState)
                } else {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        Box(contentAlignment = Alignment.Center) {
                            BtCircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}
