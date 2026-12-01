package com.sendbird.calls.quickstart.groupcall.compose.ui.room

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.calls.RoomParticipant
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.HorizontalLine
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.ProfileImage
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.SubScreenHeader
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight01
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight02

/** The participants of the room, and a row to share the room ID. */
@Composable
fun ParticipantListScreen(
    onClose: () -> Unit,
    viewModel: RoomViewModel = viewModel(),
) {
    val room by viewModel.roomState.collectAsStateWithLifecycle()
    val participants = room?.participants.orEmpty()
    val context = LocalContext.current
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SubScreenHeader(
            title = stringResource(R.string.participant_list_title, participants.size),
            icon = R.drawable.icon_close,
            iconContentDescription = stringResource(R.string.close),
            onIconClick = onClose,
        )
        LazyColumn {
            items(participants, key = { it.participantId }) { participant -> ParticipantRow(participant) }
            item {
                ShareRoomIdRow(onClick = {
                    val roomId = room?.roomId ?: return@ShareRoomIdRow
                    val send = Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, roomId).setType("text/plain")
                    context.startActivity(Intent.createChooser(send, null))
                })
            }
        }
    }
}

@Composable
private fun ParticipantRow(participant: RoomParticipant) {
    ListRow(icon = { ProfileImage(participant.profileUrl, 36.dp) }) {
        Column(Modifier.align(Alignment.TopStart).padding(top = 8.dp)) {
            Text(
                text = participant.nickname?.takeIf { it.isNotEmpty() } ?: stringResource(R.string.no_nickname),
                color = OnLight01,
                fontSize = 16.sp,
            )
            Text(
                text = stringResource(R.string.user_id_template, participant.userId),
                color = OnLight02,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun ShareRoomIdRow(onClick: () -> Unit) {
    ListRow(
        modifier = Modifier.clickable(onClick = onClick),
        icon = { Image(painterResource(R.drawable.icon_copy), contentDescription = null, modifier = Modifier.size(24.dp)) },
    ) {
        Text(
            text = stringResource(R.string.participant_list_share_room_id),
            color = OnLight01,
            fontSize = 16.sp,
            modifier = Modifier.align(Alignment.CenterStart),
        )
    }
}

/** A 56dp row: an icon area of 68dp, the content, and a divider under the content. */
@Composable
private fun ListRow(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Box(
            modifier = Modifier
                .width(68.dp)
                .height(56.dp),
            contentAlignment = Alignment.Center,
        ) { icon() }
        Box(
            Modifier
                .weight(1f)
                .height(56.dp)
        ) {
            content()
            HorizontalLine(Modifier.align(Alignment.BottomStart))
        }
    }
}
