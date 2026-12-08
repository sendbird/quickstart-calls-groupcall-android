package com.sendbird.calls.quickstart.groupcall.compose.ui.room

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.sendbird.calls.AudioDevice
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.ImageButton
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.icon
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.Background500
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnDark01

/** The bar at the top of the room: the room ID (opens the room information), the audio device and camera buttons. */
@Composable
fun RoomHeader(
    roomId: String,
    currentAudioDevice: AudioDevice?,
    onRoomInfo: () -> Unit,
    onAudioDevice: () -> Unit,
    onSwitchCamera: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Background500),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp)
                .weight(1f)
                .fillMaxHeight()
                .clickable(role = Role.Button, onClick = onRoomInfo),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(Color(0xFFBDBDBD), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(painterResource(R.drawable.ic_group_call), contentDescription = null, modifier = Modifier.size(19.dp))
            }
            Text(
                text = roomId,
                color = OnDark01,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.01).em,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .width(136.dp),
            )
            Image(painterResource(R.drawable.icon_shevron_right), contentDescription = null, modifier = Modifier.size(24.dp))
        }
        ImageButton(
            image = currentAudioDevice.icon(),
            contentDescription = stringResource(R.string.group_call_select_audio_device_dialog_title),
            onClick = onAudioDevice,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(24.dp))
        ImageButton(
            image = R.drawable.icon_camera_flip_and,
            contentDescription = stringResource(R.string.switch_camera),
            onClick = onSwitchCamera,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(16.dp))
    }
}

/** The bar at the bottom of the room: microphone, camera, exit and the participant list. */
@Composable
fun RoomFooter(
    isAudioEnabled: Boolean,
    isVideoEnabled: Boolean,
    onMicrophoneEnabledChange: (Boolean) -> Unit,
    onVideoEnabledChange: (Boolean) -> Unit,
    onExit: () -> Unit,
    onParticipants: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(Background500),
    ) {
        Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically) {
            ImageButton(
                image = if (isAudioEnabled) R.drawable.btn_audio_off else R.drawable.btn_audio_off_selected,
                contentDescription = stringResource(R.string.mute),
                onClick = { onMicrophoneEnabledChange(!isAudioEnabled) },
                modifier = Modifier.size(48.dp),
            )
            Spacer(Modifier.width(12.dp))
            ImageButton(
                image = if (isVideoEnabled) R.drawable.btn_video_off else R.drawable.btn_video_off_selected,
                contentDescription = stringResource(R.string.turn_off_video),
                onClick = { onVideoEnabledChange(!isVideoEnabled) },
                modifier = Modifier.size(48.dp),
            )
            Spacer(Modifier.width(12.dp))
            ImageButton(
                image = R.drawable.btn_call_end,
                contentDescription = stringResource(R.string.exit),
                onClick = onExit,
                modifier = Modifier.size(48.dp),
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp)
                .width(72.dp)
                .fillMaxHeight()
                .clickable(role = Role.Button, onClick = onParticipants),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_user),
                contentDescription = null,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .size(20.dp),
            )
            Box(Modifier.height(20.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.group_call_participants),
                    color = Color.White,
                    fontSize = 12.sp,
                    letterSpacing = (-0.01).em,
                )
            }
        }
    }
}
