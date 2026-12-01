package com.sendbird.calls.quickstart.groupcall.compose.ui.room

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.sendbird.calls.SendBirdVideoView
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.calls.RoomParticipant
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.ProfileImage
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.Background500
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnDark01
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.Overlay01
import org.webrtc.RendererCommon

/** The space between the tiles. */
private val Spacing = 4.dp

/**
 * Lays out the participants as groupcall-kotlin does: two columns (one tile fills the width when alone),
 * the last tile of an odd number centered, and every row equally tall. Each tile shows a 3:4 portrait area,
 * placed toward the center of the screen. A tile keeps its video view while it stays in the same row. A tile that
 * moves to another row, e.g. when a participant leaves, is created again with a new video view.
 */
@Composable
fun ParticipantGrid(
    participants: List<RoomParticipant>,
    onSetVideoView: (participantId: String, SendBirdVideoView) -> Unit,
    onClearVideoView: (participantId: String, SendBirdVideoView) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier) {
        val count = participants.size
        if (count == 0) return@BoxWithConstraints
        val rowCount = (count + 1) / 2
        val gridWidth = maxWidth
        val gridHeight = maxHeight
        Column {
            participants.chunked(2).forEachIndexed { rowIndex, row ->
                // Rows above the middle stick to the bottom of their cells, rows below it to the top.
                val rowNumber = rowIndex + 1
                val verticalBias = when {
                    rowNumber * 2 < rowCount + 1 -> 1f
                    rowNumber * 2 > rowCount + 1 -> -1f
                    else -> 0f
                }
                val topMargin = if (rowIndex >= 1) Spacing else 0.dp
                val cellHeight = gridHeight / rowCount - topMargin
                Row(
                    modifier = Modifier
                        .padding(top = topMargin)
                        .width(gridWidth),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    row.forEachIndexed { columnIndex, participant ->
                        val isAlone = count == 1
                        val isCentered = row.size == 1
                        val cellWidth = if (isAlone) gridWidth else gridWidth / 2 - if (isCentered) 0.dp else Spacing / 2
                        // The left tile sticks to the right of its cell and the right tile to the left.
                        val horizontalBias = when {
                            isCentered -> 0f
                            columnIndex == 0 -> 1f
                            else -> -1f
                        }
                        key(participant.participantId) {
                            Box(
                                modifier = Modifier
                                    .padding(
                                        start = if (!isCentered && columnIndex == 1) Spacing / 2 else 0.dp,
                                        end = if (!isCentered && columnIndex == 0) Spacing / 2 else 0.dp,
                                    )
                                    .size(cellWidth, cellHeight),
                                contentAlignment = BiasAlignment(horizontalBias, verticalBias),
                            ) {
                                val (tileWidth, tileHeight) = portraitSize(cellWidth, cellHeight)
                                ParticipantTile(
                                    participant = participant,
                                    onSetVideoView = onSetVideoView,
                                    onClearVideoView = onClearVideoView,
                                    modifier = Modifier.size(tileWidth, tileHeight),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** The largest 3:4 portrait size that fits in [width] x [height]. */
private fun portraitSize(width: Dp, height: Dp): Pair<Dp, Dp> {
    val tileHeight = min(height, width * 4 / 3)
    return tileHeight * 3 / 4 to tileHeight
}

/** One participant: the video, or the profile image while the camera is off, and the user ID with the mute icon. */
@Composable
private fun ParticipantTile(
    participant: RoomParticipant,
    onSetVideoView: (participantId: String, SendBirdVideoView) -> Unit,
    onClearVideoView: (participantId: String, SendBirdVideoView) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.background(Background500)) {
        if (participant.isVideoEnabled) {
            if (participant.isStreaming) {
                ParticipantVideo(participant.participantId, onSetVideoView, onClearVideoView, Modifier.fillMaxSize())
            }
        } else {
            ProfileImage(participant.profileUrl, 80.dp, Modifier.align(Alignment.Center))
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .height(20.dp)
                .background(Overlay01)
                .padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!participant.isAudioEnabled) {
                Image(
                    painter = painterResource(R.drawable.icon_audio_off_red),
                    contentDescription = null,
                    modifier = Modifier.size(11.dp),
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = stringResource(R.string.user_id_template, participant.userId),
                color = OnDark01,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * A [SendBirdVideoView] for one participant. The view is set on the participant while it is on screen and cleared
 * when it leaves, which lets the SDK release it.
 */
@Composable
private fun ParticipantVideo(
    participantId: String,
    onSetVideoView: (participantId: String, SendBirdVideoView) -> Unit,
    onClearVideoView: (participantId: String, SendBirdVideoView) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val videoView = remember(participantId) {
        SendBirdVideoView(context).apply {
            setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FIT)
            setEnableHardwareScaler(true)
        }
    }
    AndroidView(factory = { videoView }, modifier = modifier)
    DisposableEffect(participantId, videoView) {
        onSetVideoView(participantId, videoView)
        onDispose { onClearVideoView(participantId, videoView) }
    }
}
