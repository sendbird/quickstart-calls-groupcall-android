package com.sendbird.calls.quickstart.groupcall.compose.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.HorizontalLine
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.ProfileImage
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.SettingsRow
import com.sendbird.calls.quickstart.groupcall.compose.ui.info.AppInfoScreen
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight01
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight02

@Composable
fun SettingsTab(
    onSignedOut: () -> Unit,
    viewModel: SettingsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isSignedOut) {
        if (uiState.isSignedOut) onSignedOut()
    }
    if (uiState.isAppInfoShown) {
        BackHandler { viewModel.setAppInfoShown(false) }
        AppInfoScreen(appId = uiState.appId, onBack = { viewModel.setAppInfoShown(false) })
    } else {
        SettingsContent(
            uiState = uiState,
            onAppInfo = { viewModel.setAppInfoShown(true) },
            onSignOut = viewModel::signOut,
        )
    }
}

@Composable
private fun SettingsContent(
    uiState: SettingsUiState,
    onAppInfo: () -> Unit,
    onSignOut: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(stringResource(R.string.settings_title), color = OnLight01, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        HorizontalLine()
        ProfileImage(
            profileUrl = uiState.profileUrl,
            size = 64.dp,
            modifier = Modifier
                .padding(top = 20.dp)
                .align(Alignment.CenterHorizontally),
        )
        Text(
            text = uiState.nickname?.takeIf { it.isNotEmpty() } ?: stringResource(R.string.no_nickname),
            color = OnLight01,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = (-0.01).em,
            modifier = Modifier
                .padding(top = 6.dp)
                .align(Alignment.CenterHorizontally),
        )
        Text(
            text = uiState.userId?.takeIf { it.isNotEmpty() }?.let { stringResource(R.string.user_id_template, it) }
                ?: stringResource(R.string.no_nickname),
            color = OnLight02,
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        HorizontalLine(Modifier.padding(start = 16.dp, top = 19.dp, end = 16.dp))
        SettingsRow(
            icon = R.drawable.icon_info,
            title = stringResource(R.string.settings_application_information),
            onClick = onAppInfo,
            trailingIcon = R.drawable.icon_chevron_right,
        )
        HorizontalLine(Modifier.padding(horizontal = 16.dp))
        SettingsRow(icon = R.drawable.icon_leave, title = stringResource(R.string.settings_sign_out), onClick = onSignOut)
        HorizontalLine(Modifier.padding(horizontal = 16.dp))
    }
}

@Preview
@Composable
private fun SettingsPreview() {
    SettingsContent(
        uiState = SettingsUiState(userId = "alice", nickname = "Alice"),
        onAppInfo = {},
        onSignOut = {},
    )
}
