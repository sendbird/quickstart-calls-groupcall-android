package com.sendbird.calls.quickstart.groupcall.compose.calls

import android.util.Log
import com.sendbird.calls.AudioDevice
import com.sendbird.calls.LocalParticipant
import com.sendbird.calls.Participant
import com.sendbird.calls.ParticipantState
import com.sendbird.calls.RemoteParticipant
import com.sendbird.calls.Room
import com.sendbird.calls.RoomInvitation
import com.sendbird.calls.RoomListener
import com.sendbird.calls.SendBirdException
import com.sendbird.calls.SendBirdVideoView
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** A snapshot of one participant that the UI can render. */
data class RoomParticipant(
    val participantId: String,
    val userId: String,
    val nickname: String?,
    val profileUrl: String?,
    val isLocal: Boolean,
    val isAudioEnabled: Boolean,
    val isVideoEnabled: Boolean,
    /** Whether the participant's media is flowing, so that a video view can show it. */
    val isStreaming: Boolean,
) {
}

/** A snapshot of a [Room] that the UI can render. */
data class RoomState(
    val roomId: String,
    val createdBy: String,
    /** The local participant first, then the others in the order they entered. */
    val participants: List<RoomParticipant>,
    val currentAudioDevice: AudioDevice?,
    val availableAudioDevices: Set<AudioDevice>,
    val isDeleted: Boolean = false,
    val isExited: Boolean = false,
) {
    val localParticipant: RoomParticipant? get() = participants.firstOrNull { it.isLocal }
}

/**
 * Wraps the [Room] the user entered: it turns the SDK's [RoomListener] events into [state] and exposes the
 * controls of the group call (microphone, camera, audio device, video views and exit).
 */
class RoomSession(private val room: Room) {
    private val _state = MutableStateFlow(snapshot())
    val state: StateFlow<RoomState> = _state.asStateFlow()

    val roomId: String get() = room.roomId

    private val listener = object : RoomListener {
        override fun onRemoteParticipantEntered(participant: RemoteParticipant) = refresh()
        override fun onRemoteParticipantExited(participant: RemoteParticipant) = refresh()
        override fun onRemoteParticipantStreamStarted(participant: RemoteParticipant) = refresh()
        override fun onRemoteVideoSettingsChanged(participant: RemoteParticipant) = refresh()
        override fun onRemoteAudioSettingsChanged(participant: RemoteParticipant) = refresh()
        override fun onLocalParticipantDisconnected(participant: LocalParticipant) = refresh()
        override fun onLocalParticipantReconnected(participant: LocalParticipant) = refresh()
        override fun onAudioDeviceChanged(currentAudioDevice: AudioDevice?, availableAudioDevices: Set<AudioDevice>) = refresh()
        override fun onDeleted() = _state.update { it.copy(isDeleted = true) }
        override fun onError(e: SendBirdException, participant: Participant?) {
            Log.w(TAG, "Room error (participant: ${participant?.participantId}): ${e.message}")
        }
        // Custom items and invitations are not used in this sample.
        override fun onCustomItemsUpdated(updatedKeys: List<String>) = Unit
        override fun onCustomItemsDeleted(deletedKeys: List<String>) = Unit
        override fun onInvitationAccepted(roomInvitation: RoomInvitation) = Unit
        override fun onInvitationDeclined(roomInvitation: RoomInvitation) = Unit
        override fun onInvitationCanceled(roomInvitation: RoomInvitation) = Unit
    }

    init {
        // [Calls] RoomListener reports what happens in the room.
        room.addListener(LISTENER_ID, listener)
    }

    fun setMicrophoneEnabled(enabled: Boolean) {
        // [Calls] Mute or unmute the local microphone. Others get onRemoteAudioSettingsChanged().
        val local = room.localParticipant ?: return
        if (enabled) local.unmuteMicrophone() else local.muteMicrophone()
        refresh()
    }

    fun setVideoEnabled(enabled: Boolean) {
        // [Calls] Start or stop sending the local camera. Others get onRemoteVideoSettingsChanged().
        val local = room.localParticipant ?: return
        if (enabled) local.startVideo() else local.stopVideo()
        refresh()
    }

    fun switchCamera() {
        // [Calls] Switch between the front and back cameras.
        room.localParticipant?.switchCamera { e -> if (e != null) Log.w(TAG, "switchCamera() failed: ${e.message}") }
    }

    fun selectAudioDevice(device: AudioDevice) {
        // [Calls] Route the room audio to the earpiece, speaker, wired headset or Bluetooth.
        room.selectAudioDevice(device) { e ->
            if (e != null) Log.w(TAG, "selectAudioDevice($device) failed: ${e.message}")
            refresh()
        }
    }

    /**
     * Shows [participantId]'s video in [videoView]. The SDK initializes the view and starts rendering.
     * Works for the local participant (own camera) and for remote participants.
     */
    fun setVideoView(participantId: String, videoView: SendBirdVideoView) {
        val participant = findParticipant(participantId) ?: return
        if (participant.videoView !== videoView) participant.videoView = videoView // [Calls]
    }

    /** Stops rendering into [videoView] and lets the SDK release it. Call this when the view leaves the screen. */
    fun clearVideoView(participantId: String, videoView: SendBirdVideoView) {
        val participant = findParticipant(participantId) ?: return
        // [Calls] Setting null stops rendering and releases the view that was set before.
        if (participant.videoView === videoView) participant.videoView = null
    }

    /** Leaves the room. Others get onRemoteParticipantExited(). */
    fun exit() {
        if (_state.value.isExited) return
        try {
            room.exit() // [Calls]
        } catch (e: SendBirdException) {
            Log.w(TAG, "exit() failed: ${e.message}")
        }
        _state.update { it.copy(isExited = true) }
    }

    /** Stops listening to the room. */
    fun close() {
        room.removeListener(LISTENER_ID) // [Calls]
    }

    private fun findParticipant(participantId: String): Participant? =
        room.participants.firstOrNull { it.participantId == participantId } // [Calls]

    private fun refresh() = _state.update { current ->
        snapshot().copy(isDeleted = current.isDeleted, isExited = current.isExited)
    }

    private fun snapshot(): RoomState = RoomState(
        roomId = room.roomId,
        createdBy = room.createdBy,
        participants = room.participants
            .sortedBy { if (it is LocalParticipant) Long.MIN_VALUE else it.enteredAt }
            .map { it.toRoomParticipant() },
        currentAudioDevice = room.currentAudioDevice,
        availableAudioDevices = room.availableAudioDevices,
    )

    private fun Participant.toRoomParticipant() = RoomParticipant(
        participantId = participantId,
        userId = user.userId,
        nickname = user.nickname,
        profileUrl = user.profileUrl,
        isLocal = this is LocalParticipant,
        isAudioEnabled = isAudioEnabled,
        isVideoEnabled = isVideoEnabled,
        // A remote participant's video can be shown once their stream is connected.
        isStreaming = this is LocalParticipant || state == ParticipantState.CONNECTED,
    )

    private companion object {
        const val LISTENER_ID = "RoomSession"
    }
}
