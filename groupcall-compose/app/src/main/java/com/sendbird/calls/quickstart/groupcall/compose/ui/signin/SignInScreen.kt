package com.sendbird.calls.quickstart.groupcall.compose.ui.signin

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.PurpleButton
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.SampleTextField
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight01
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight02

@Composable
fun SignInScreen(
    onSignedIn: () -> Unit,
    viewModel: SignInViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(uiState.isSignedIn) {
        if (uiState.isSignedIn) onSignedIn()
    }
    // Errors are shown as a toast, as in the root sample.
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.onErrorShown()
        }
    }
    SignInContent(
        uiState = uiState,
        version = stringResource(R.string.version_template, viewModel.appVersion, viewModel.sdkVersion),
        onAppIdChange = viewModel::onAppIdChange,
        onUserIdChange = viewModel::onUserIdChange,
        onAccessTokenChange = viewModel::onAccessTokenChange,
        onSignIn = viewModel::signIn,
    )
}

@Composable
private fun SignInContent(
    uiState: SignInUiState,
    version: String,
    onAppIdChange: (String) -> Unit,
    onUserIdChange: (String) -> Unit,
    onAccessTokenChange: (String) -> Unit,
    onSignIn: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            // Tapping outside the fields hides the keyboard.
            .clickable(remember { MutableInteractionSource() }, indication = null) { focusManager.clearFocus() }
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(56.dp))
            Image(painterResource(R.mipmap.ic_launcher), contentDescription = null, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.sign_in_title),
                color = OnLight01,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(36.dp))
            SampleTextField(uiState.appId, onAppIdChange, stringResource(R.string.sign_in_hint_application_id))
            Spacer(Modifier.height(16.dp))
            SampleTextField(uiState.userId, onUserIdChange, stringResource(R.string.sign_in_hint_user_id))
            Spacer(Modifier.height(16.dp))
            SampleTextField(
                uiState.accessToken,
                onAccessTokenChange,
                stringResource(R.string.sign_in_hint_access_token),
                isPassword = true,
            )
            Spacer(Modifier.height(32.dp))
            PurpleButton(
                text = stringResource(R.string.sign_in_button),
                onClick = onSignIn,
                enabled = !uiState.isLoading,
            )
        }
        Text(
            text = version,
            color = OnLight02,
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp),
        )
    }
}

@Preview
@Composable
private fun SignInPreview() {
    SignInContent(
        uiState = SignInUiState(appId = "YOUR_APP_ID", userId = "alice"),
        version = "Quickstart 1.0.0   SDK 1.12.5",
        onAppIdChange = {},
        onUserIdChange = {},
        onAccessTokenChange = {},
        onSignIn = {},
    )
}
