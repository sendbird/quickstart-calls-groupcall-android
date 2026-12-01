package com.sendbird.calls.quickstart.groupcall.compose.ui.preview

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.PurpleButton
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.SubScreenHeader
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight01

/** Shows the front camera and lets the user choose to enter with the microphone or camera off. */
@Composable
fun PreviewScreen(
    onEntered: (roomId: String) -> Unit,
    onEnterFailed: (message: String) -> Unit,
    onClose: () -> Unit,
    viewModel: PreviewViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isEntered) {
        if (uiState.isEntered) onEntered(uiState.roomId)
    }
    LaunchedEffect(uiState.enterError) {
        uiState.enterError?.let(onEnterFailed)
    }
    // Runs after the camera preview below has left the screen and released the camera.
    LaunchedEffect(uiState.isEntering) {
        if (uiState.isEntering) viewModel.onCameraReleased()
    }
    // Closing the screen does not cancel entering in the SDK: the user would be in the room without the room screen
    // to exit it. Like the room screen, this screen cannot be closed while entering.
    BackHandler(enabled = uiState.isEntering) {}

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SubScreenHeader(
            title = stringResource(R.string.preview_title),
            icon = R.drawable.icon_close,
            iconContentDescription = stringResource(R.string.close),
            onIconClick = { if (!uiState.isEntering) onClose() },
        )
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Box(
                Modifier
                    .padding(top = 24.dp)
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(3.3.dp))
                    .background(Color.Black)
            ) {
                if (!uiState.isEntering) CameraPreview(Modifier.fillMaxSize())
            }
            Column(Modifier.padding(top = 16.dp)) {
                PreviewCheckbox(stringResource(R.string.preview_mute_my_audio), uiState.isAudioMuted, viewModel::setAudioMuted)
                PreviewCheckbox(stringResource(R.string.preview_turn_off_my_video), uiState.isVideoOff, viewModel::setVideoOff)
            }
            PurpleButton(
                text = stringResource(R.string.preview_enter),
                onClick = viewModel::enter,
                enabled = !uiState.isEntering,
                letterSpacing = 0.03.em,
                modifier = Modifier.padding(top = 24.dp),
            )
        }
    }
}

/** A check box with a label, like the `CheckBox` of groupcall-kotlin. */
@Composable
private fun PreviewCheckbox(text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .padding(start = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFF03DAC5),
                    uncheckedColor = Color(0x8A000000),
                    checkmarkColor = Color.White,
                ),
                // The box of an AppCompat check box is 18dp, a little smaller than the Material 3 one.
                modifier = Modifier.scale(0.9f),
            )
        }
        Text(text, color = OnLight01, fontSize = 16.sp, modifier = Modifier.padding(start = 2.dp))
    }
}
