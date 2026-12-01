package com.sendbird.calls.quickstart.groupcall.compose.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sendbird.calls.quickstart.groupcall.compose.calls.RoomsManager
import com.sendbird.calls.quickstart.groupcall.compose.data.PrefStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val userId: String? = null,
    val nickname: String? = null,
    val profileUrl: String? = null,
    val appId: String = "",
    /** The application information is shown inside the Settings tab, as in groupcall-kotlin. */
    val isAppInfoShown: Boolean = false,
    val isSigningOut: Boolean = false,
    val isSignedOut: Boolean = false,
)

class SettingsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(
        SettingsUiState(
            userId = RoomsManager.currentUser?.userId,
            nickname = RoomsManager.currentUser?.nickname,
            profileUrl = RoomsManager.currentUser?.profileUrl,
            appId = RoomsManager.applicationId,
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setAppInfoShown(shown: Boolean) = _uiState.update { it.copy(isAppInfoShown = shown) }

    fun signOut() {
        if (_uiState.value.isSigningOut) return
        _uiState.update { it.copy(isSigningOut = true) }
        viewModelScope.launch {
            RoomsManager.deauthenticate()
            PrefStore.clearUser()
            _uiState.update { it.copy(isSigningOut = false, isSignedOut = true) }
        }
    }
}
