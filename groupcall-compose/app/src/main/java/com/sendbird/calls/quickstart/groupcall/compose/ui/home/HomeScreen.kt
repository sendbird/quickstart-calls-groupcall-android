package com.sendbird.calls.quickstart.groupcall.compose.ui.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.HorizontalLine
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.RequestPermissionsOnce
import com.sendbird.calls.quickstart.groupcall.compose.ui.settings.SettingsTab
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.Background300
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.Background500
import kotlinx.coroutines.launch

/** The tabs at the bottom of the main screen. Each has a filled icon for when it is selected. */
private enum class HomeTab(
    @StringRes val title: Int,
    @DrawableRes val icon: Int,
    @DrawableRes val selectedIcon: Int,
) {
    DASHBOARD(R.string.dashboard_rooms, R.drawable.icon_rooms_grey, R.drawable.icon_rooms_filled),
    SETTINGS(R.string.settings_title, R.drawable.icon_settings_grey, R.drawable.icon_settings_filled),
}

/** The main screen: the dashboard and the settings in two tabs. */
@Composable
fun HomeScreen(
    enterError: String?,
    onEnterErrorShown: () -> Unit,
    onOpenPreview: (roomId: String) -> Unit,
    onEnteredNewRoom: (roomId: String) -> Unit,
    onSignedOut: () -> Unit,
) {
    val pagerState = rememberPagerState { HomeTab.entries.size }
    val scope = rememberCoroutineScope()
    RequestPermissionsOnce()

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
            beyondViewportPageCount = 1, // Keep both tabs loaded, like a ViewPager2 with fragments.
        ) { page ->
            when (HomeTab.entries[page]) {
                HomeTab.DASHBOARD -> DashboardTab(
                    enterError = enterError,
                    onEnterErrorShown = onEnterErrorShown,
                    onOpenPreview = onOpenPreview,
                    onEnteredNewRoom = onEnteredNewRoom,
                )
                HomeTab.SETTINGS -> SettingsTab(onSignedOut = onSignedOut)
            }
        }
        HorizontalLine()
        Row(Modifier.height(56.dp)) {
            HomeTab.entries.forEachIndexed { index, tab ->
                val isSelected = index == pagerState.currentPage
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clickable { scope.launch { pagerState.animateScrollToPage(index) } },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(if (isSelected) tab.selectedIcon else tab.icon),
                        contentDescription = stringResource(tab.title),
                        colorFilter = ColorFilter.tint(if (isSelected) Background500 else Background300),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}
