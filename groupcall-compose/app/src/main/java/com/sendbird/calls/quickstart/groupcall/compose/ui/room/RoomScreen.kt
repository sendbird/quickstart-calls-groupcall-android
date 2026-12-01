package com.sendbird.calls.quickstart.groupcall.compose.ui.room

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.SingleChoiceDialog
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.toStringRes
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.RoomBackground

@Composable
fun RoomScreen(
    onRoomInfo: (roomId: String) -> Unit,
    onParticipants: (roomId: String) -> Unit,
    onExited: () -> Unit,
    viewModel: RoomViewModel = viewModel(),
) {
    val room by viewModel.roomState.collectAsStateWithLifecycle()
    val showsCreatedRoomDialog by viewModel.showsCreatedRoomDialog.collectAsStateWithLifecycle()
    var showsAudioDeviceDialog by rememberSaveable { mutableStateOf(false) }

    // Leave the screen when the user is no longer in the room (left, or the room was deleted).
    val context = LocalContext.current
    val isGone = room == null || room?.isExited == true
    LaunchedEffect(isGone, room?.isDeleted) {
        if (room?.isDeleted == true) {
            Toast.makeText(context, R.string.group_call_room_deleted, Toast.LENGTH_SHORT).show()
            viewModel.exit()
        }
        if (isGone) onExited()
    }

    // The back button is ignored so that the group call is not left by accident, as in groupcall-kotlin.
    BackHandler {}

    // Keep the screen on during the group call.
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    val state = room ?: return
    val localParticipant = state.localParticipant
    Column(
        Modifier
            .fillMaxSize()
            .background(RoomBackground)
    ) {
        RoomHeader(
            roomId = state.roomId,
            currentAudioDevice = state.currentAudioDevice,
            onRoomInfo = { onRoomInfo(state.roomId) },
            onAudioDevice = { showsAudioDeviceDialog = true },
            onSwitchCamera = viewModel::switchCamera,
        )
        ParticipantGrid(
            participants = state.participants,
            onSetVideoView = viewModel::setVideoView,
            onClearVideoView = viewModel::clearVideoView,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(4.dp),
        )
        RoomFooter(
            isAudioEnabled = localParticipant?.isAudioEnabled ?: false,
            isVideoEnabled = localParticipant?.isVideoEnabled ?: false,
            onMicrophoneEnabledChange = viewModel::setMicrophoneEnabled,
            onVideoEnabledChange = viewModel::setVideoEnabled,
            onExit = viewModel::exit,
            onParticipants = { onParticipants(state.roomId) },
        )
    }

    if (showsCreatedRoomDialog) {
        CreatedRoomDialog(roomId = state.roomId, onDismiss = viewModel::onCreatedRoomDialogDismissed)
    }
    if (showsAudioDeviceDialog) {
        SingleChoiceDialog(
            title = stringResource(R.string.group_call_select_audio_device_dialog_title),
            items = state.availableAudioDevices.toList(),
            selected = state.currentAudioDevice,
            itemText = { stringResource(it.toStringRes()) },
            onSelect = viewModel::selectAudioDevice,
            onDismiss = { showsAudioDeviceDialog = false },
        )
    }
}
