package com.sendbird.calls.quickstart.groupcall.compose.ui.room

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sendbird.calls.AudioDevice
import com.sendbird.calls.SendBirdVideoView
import com.sendbird.calls.quickstart.groupcall.compose.calls.RoomState
import com.sendbird.calls.quickstart.groupcall.compose.calls.RoomsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

/**
 * The room the user is in, for the room screen and its information and participant screens.
 * The room itself is kept by RoomsManager, so the group call continues when these screens are closed.
 */
class RoomViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    private val roomId: String = checkNotNull(savedStateHandle["roomId"])
    private val session = RoomsManager.activeRoom.value?.takeIf { it.roomId == roomId }

    /** `null` if the user is no longer in the room. */
    val roomState: StateFlow<RoomState?> =
        (session?.state ?: flowOf(null)).stateIn(viewModelScope, SharingStarted.Eagerly, session?.state?.value)

    /** Whether to show the room ID to share, once, after the room was created. */
    val showsCreatedRoomDialog: StateFlow<Boolean> = savedStateHandle.getStateFlow(
        KEY_SHOWS_CREATED_ROOM_DIALOG,
        savedStateHandle.get<Boolean>("isNewlyCreated") ?: false,
    )

    fun onCreatedRoomDialogDismissed() {
        savedStateHandle[KEY_SHOWS_CREATED_ROOM_DIALOG] = false
    }

    fun setMicrophoneEnabled(enabled: Boolean) {
        session?.setMicrophoneEnabled(enabled)
    }

    fun setVideoEnabled(enabled: Boolean) {
        session?.setVideoEnabled(enabled)
    }

    fun switchCamera() {
        session?.switchCamera()
    }

    fun selectAudioDevice(device: AudioDevice) {
        session?.selectAudioDevice(device)
    }

    fun setVideoView(participantId: String, videoView: SendBirdVideoView) {
        session?.setVideoView(participantId, videoView)
    }

    fun clearVideoView(participantId: String, videoView: SendBirdVideoView) {
        session?.clearVideoView(participantId, videoView)
    }

    fun exit() {
        session?.exit()
    }

    private companion object {
        const val KEY_SHOWS_CREATED_ROOM_DIALOG = "showsCreatedRoomDialog"
    }
}
