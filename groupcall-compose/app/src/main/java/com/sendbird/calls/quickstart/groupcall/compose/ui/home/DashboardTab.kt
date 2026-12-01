package com.sendbird.calls.quickstart.groupcall.compose.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sendbird.calls.User
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.calls.RoomsManager
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.HorizontalLine
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.ProfileImage
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.PurpleButton
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.SampleAlertDialog
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.SampleTextField
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.rememberWithCallPermissions
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.Background200
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight01
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight02
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.Purple

/** Creates a room, or finds a room by its ID, like the dashboard of groupcall-kotlin. */
@Composable
fun DashboardTab(
    enterError: String?,
    onEnterErrorShown: () -> Unit,
    onOpenPreview: (roomId: String) -> Unit,
    onEnteredNewRoom: (roomId: String) -> Unit,
    viewModel: DashboardViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val withPermissions = rememberWithCallPermissions()

    LaunchedEffect(uiState.roomToPreview, uiState.createdRoom) {
        val roomToPreview = uiState.roomToPreview
        val createdRoom = uiState.createdRoom
        if (roomToPreview == null && createdRoom == null) return@LaunchedEffect
        viewModel.onNavigated()
        if (roomToPreview != null) withPermissions { onOpenPreview(roomToPreview) }
        if (createdRoom != null) onEnteredNewRoom(createdRoom)
    }
    LaunchedEffect(enterError) {
        enterError?.let {
            viewModel.showEnterError(it)
            onEnterErrorShown()
        }
    }

    DashboardContent(
        user = RoomsManager.currentUser,
        uiState = uiState,
        onRoomIdChange = viewModel::onRoomIdChange,
        onCreateRoom = { withPermissions { viewModel.createAndEnterRoom() } },
        onEnterRoom = viewModel::fetchRoom,
    )

    uiState.errorDialog?.let { dialog ->
        SampleAlertDialog(dialog.title, dialog.message, onDismiss = viewModel::onErrorDialogDismissed)
    }
}

@Composable
private fun DashboardContent(
    user: User?,
    uiState: DashboardUiState,
    onRoomIdChange: (String) -> Unit,
    onCreateRoom: () -> Unit,
    onEnterRoom: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var isRoomIdFocused by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxSize()
            .background(Background200)
            .verticalScroll(rememberScrollState())
            // Tapping outside the room ID field hides the keyboard.
            .clickable(remember { MutableInteractionSource() }, indication = null) { focusManager.clearFocus() }
    ) {
        CurrentUser(user)
        HorizontalLine()

        DashboardCard(
            icon = R.drawable.icon_room_add,
            title = stringResource(R.string.dashboard_create_room_title),
            description = stringResource(R.string.dashboard_create_room_description),
            modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp),
        ) {
            PurpleButton(
                text = stringResource(R.string.dashboard_create_room_button),
                onClick = onCreateRoom,
                letterSpacing = 0.03.em,
                modifier = Modifier.padding(top = 24.dp),
            )
        }

        DashboardCard(
            icon = R.drawable.icon_join,
            title = stringResource(R.string.dashboard_enter_with_room_id_title),
            description = stringResource(R.string.dashboard_enter_with_room_id_description),
            modifier = Modifier.padding(start = 24.dp, top = 16.dp, end = 24.dp, bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier
                    .padding(top = 24.dp)
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SampleTextField(
                    value = uiState.roomId,
                    onValueChange = onRoomIdChange,
                    label = stringResource(R.string.dashboard_hint_room_id),
                    onFocusChange = { isRoomIdFocused = it },
                    modifier = Modifier.weight(1f),
                )
                // "Enter" appears while the field is focused or has text.
                if (isRoomIdFocused || uiState.roomId.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(width = 52.dp, height = 32.dp)
                            .clickable(role = Role.Button, onClick = onEnterRoom),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.dashboard_button_enter),
                            color = Purple,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.03.em,
                        )
                    }
                }
            }
        }
    }
}

/** The signed-in user's profile image, nickname and user ID at the top. */
@Composable
private fun CurrentUser(user: User?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Color.White)
            .padding(start = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileImage(user?.profileUrl, 34.dp)
        // The texts start at the top of the profile image.
        Column(
            Modifier
                .padding(start = 8.dp)
                .height(34.dp)
        ) {
            Text(
                text = user?.nickname?.takeIf { it.isNotEmpty() } ?: stringResource(R.string.no_nickname),
                color = OnLight01,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.01).em,
            )
            Text(
                text = user?.userId?.takeIf { it.isNotEmpty() }?.let { stringResource(R.string.user_id_template, it) }
                    ?: stringResource(R.string.no_nickname),
                color = OnLight02,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun DashboardCard(
    @DrawableRes icon: Int,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = Color.White,
        shadowElevation = 12.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(24.dp)) {
            Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(16.dp))
            Text(title, color = OnLight01, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                text = description,
                color = OnLight02,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-0.01).em,
                lineHeight = 20.sp,
            )
            content()
        }
    }
}

@Preview
@Composable
private fun DashboardPreview() {
    DashboardContent(
        user = null,
        uiState = DashboardUiState(),
        onRoomIdChange = {},
        onCreateRoom = {},
        onEnterRoom = {},
    )
}
