package com.sendbird.calls.quickstart.groupcall.compose.ui.signin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sendbird.calls.quickstart.groupcall.compose.calls.RoomsManager
import com.sendbird.calls.quickstart.groupcall.compose.data.PrefStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignInUiState(
    val appId: String = "",
    val userId: String = "",
    val accessToken: String = "",
    val isLoading: Boolean = false,
    /** Shown as a toast. */
    val errorMessage: String? = null,
    val isSignedIn: Boolean = false,
)

class SignInViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(
        // Fill in the fields with the last signed-in user.
        SignInUiState(
            appId = PrefStore.appId.orEmpty(),
            userId = PrefStore.userId.orEmpty(),
            accessToken = PrefStore.accessToken.orEmpty(),
        )
    )
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    val sdkVersion: String = RoomsManager.sdkVersion

    val appVersion: String = application.packageManager
        .getPackageInfo(application.packageName, 0).versionName.orEmpty()

    fun onAppIdChange(value: String) = _uiState.update { it.copy(appId = value.trim()) }

    fun onUserIdChange(value: String) = _uiState.update { it.copy(userId = value.trim()) }

    fun onAccessTokenChange(value: String) = _uiState.update { it.copy(accessToken = value.trim()) }

    fun onErrorShown() = _uiState.update { it.copy(errorMessage = null) }

    fun signIn() {
        val state = _uiState.value
        if (state.isLoading || state.appId.isEmpty()) return
        if (!RoomsManager.init(getApplication(), state.appId)) return
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val accessToken = state.accessToken.ifEmpty { null }
                RoomsManager.authenticate(state.userId, accessToken)
                PrefStore.appId = state.appId
                PrefStore.userId = state.userId
                PrefStore.accessToken = accessToken
                _uiState.update { it.copy(isLoading = false, isSignedIn = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message.orEmpty()) }
            }
        }
    }
}
