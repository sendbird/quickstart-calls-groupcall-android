package com.sendbird.calls.quickstart.groupcall.compose.ui.room

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.ImageButton
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.SampleDialog
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight01
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight02
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.Purple

/** Shown once after creating a room: the room ID to share, with a copy button. */
@Composable
fun CreatedRoomDialog(roomId: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    SampleDialog(onDismiss) {
        Column(Modifier.padding(start = 24.dp, top = 20.dp, end = 24.dp, bottom = 20.dp)) {
            Text(
                text = stringResource(R.string.group_call_created_room_title),
                color = OnLight01,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = stringResource(R.string.group_call_created_room_message),
                color = OnLight02,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(top = 15.dp),
            )
            Row(
                modifier = Modifier
                    .padding(top = 24.dp)
                    .fillMaxWidth()
                    .background(Color(0xFFEEEEEE), RoundedCornerShape(4.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.group_call_room_id), color = OnLight01, fontSize = 12.sp)
                    Text(
                        text = roomId,
                        color = OnLight02,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                ImageButton(
                    image = R.drawable.icon_copy,
                    contentDescription = stringResource(R.string.copy),
                    onClick = {
                        context.copyText(roomId)
                        Toast.makeText(context, R.string.group_call_copied, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .padding(start = 16.dp)
                        .size(24.dp),
                )
            }
            Box(
                modifier = Modifier
                    .padding(top = 32.dp)
                    .align(Alignment.End)
                    .size(width = 36.dp, height = 32.dp)
                    .clickable(role = Role.Button, onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.ok),
                    color = Purple,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.03.em,
                )
            }
        }
    }
}

private fun Context.copyText(text: String) {
    val clipboard = getSystemService(ClipboardManager::class.java)
    clipboard.setPrimaryClip(ClipData.newPlainText("Room ID", text))
}
