package com.sendbird.calls.quickstart.groupcall.compose.ui.home

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sendbird.calls.SendBirdError
import com.sendbird.calls.SendBirdException
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.calls.RoomsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** An error shown in a dialog. */
data class ErrorDialog(val title: String, val message: String)

data class DashboardUiState(
    val roomId: String = "",
    val isLoading: Boolean = false,
    val errorDialog: ErrorDialog? = null,
    /** A room that was found by its ID: the screen opens its preview and then calls [DashboardViewModel.onNavigated]. */
    val roomToPreview: String? = null,
    /** A room that was created and entered: the screen opens it and then calls [DashboardViewModel.onNavigated]. */
    val createdRoom: String? = null,
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun onRoomIdChange(value: String) = _uiState.update { it.copy(roomId = value.trim()) }

    /** Creates a room and enters it with the microphone and camera on, as groupcall-kotlin does. */
    fun createAndEnterRoom() = load(R.string.dashboard_can_not_create_room, ::createRoomErrorMessage) {
        val room = RoomsManager.createRoom()
        RoomsManager.enter(room, isAudioEnabled = true, isVideoEnabled = true)
        _uiState.update { it.copy(createdRoom = room.roomId) }
    }

    /** Finds the room with the entered ID and opens its preview. */
    fun fetchRoom() {
        val roomId = _uiState.value.roomId
        if (roomId.isEmpty()) return
        load(R.string.dashboard_incorrect_room_id, ::fetchRoomErrorMessage) {
            val room = RoomsManager.fetchRoom(roomId)
            _uiState.update { it.copy(roomToPreview = room.roomId) }
        }
    }

    /** Shows an error from entering a room in the preview. */
    fun showEnterError(message: String) {
        val title = getApplication<Application>().getString(R.string.dashboard_can_not_enter_room)
        _uiState.update { it.copy(errorDialog = ErrorDialog(title, message)) }
    }

    fun onErrorDialogDismissed() = _uiState.update { it.copy(errorDialog = null) }

    fun onNavigated() = _uiState.update { it.copy(roomToPreview = null, createdRoom = null) }

    private fun load(@StringRes errorTitle: Int, errorMessage: (Exception) -> String, block: suspend () -> Unit) {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                block()
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                val title = getApplication<Application>().getString(errorTitle)
                _uiState.update { it.copy(isLoading = false, errorDialog = ErrorDialog(title, errorMessage(e))) }
            }
        }
    }

    private fun createRoomErrorMessage(e: Exception): String =
        if ((e as? SendBirdException)?.code == SendBirdError.ERR_INVALID_PARAMS) {
            getApplication<Application>().getString(R.string.dashboard_invalid_room_params)
        } else {
            e.message ?: UNKNOWN_ERROR
        }

    private fun fetchRoomErrorMessage(e: Exception): String =
        // 400200: no room has the ID.
        if ((e as? SendBirdException)?.code == 400200) {
            getApplication<Application>().getString(R.string.dashboard_incorrect_room_id_body)
        } else {
            e.message ?: UNKNOWN_ERROR
        }

    private companion object {
        const val UNKNOWN_ERROR = "unknown sendbird error"
    }
}
