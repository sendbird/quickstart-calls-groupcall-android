package com.sendbird.calls.quickstart.groupcall.compose.ui.preview

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sendbird.calls.SendBirdError
import com.sendbird.calls.SendBirdException
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.calls.RoomsManager
import com.sendbird.calls.quickstart.groupcall.compose.ui.navigation.PreviewRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PreviewUiState(
    val roomId: String,
    val isAudioMuted: Boolean = false,
    val isVideoOff: Boolean = false,
    val isEntering: Boolean = false,
    val isEntered: Boolean = false,
    /** Why the room could not be entered. The screen closes and the dashboard shows it. */
    val enterError: String? = null,
)

class PreviewViewModel(application: Application, savedStateHandle: SavedStateHandle) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(PreviewUiState(roomId = savedStateHandle.toRoute<PreviewRoute>().roomId))
    val uiState: StateFlow<PreviewUiState> = _uiState.asStateFlow()

    fun setAudioMuted(muted: Boolean) = _uiState.update { it.copy(isAudioMuted = muted) }

    fun setVideoOff(off: Boolean) = _uiState.update { it.copy(isVideoOff = off) }

    /** Starts entering: the screen first removes the camera preview, then calls [onCameraReleased]. */
    fun enter() {
        if (_uiState.value.isEntering) return
        _uiState.update { it.copy(isEntering = true) }
    }

    /** Enters the room once the camera preview has released the camera, so that the SDK can open it. */
    fun onCameraReleased() {
        val state = _uiState.value
        viewModelScope.launch {
            try {
                val room = RoomsManager.getCachedRoom(state.roomId) ?: RoomsManager.fetchRoom(state.roomId)
                RoomsManager.enter(room, isAudioEnabled = !state.isAudioMuted, isVideoEnabled = !state.isVideoOff)
                _uiState.update { it.copy(isEntered = true) }
            } catch (e: Exception) {
                val message = if ((e as? SendBirdException)?.code == SendBirdError.ERR_PARTICIPANTS_LIMIT_EXCEEDED_IN_ROOM) {
                    getApplication<Application>().getString(R.string.dashboard_can_not_enter_room_max_participants_count_exceeded)
                } else {
                    e.message ?: "unknown sendbird error"
                }
                _uiState.update { it.copy(isEntering = false, enterError = message) }
            }
        }
    }
}
