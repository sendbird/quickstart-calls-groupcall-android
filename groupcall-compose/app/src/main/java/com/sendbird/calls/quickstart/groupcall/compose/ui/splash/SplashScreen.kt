package com.sendbird.calls.quickstart.groupcall.compose.ui.splash

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sendbird.calls.SendBirdException
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.calls.RoomsManager
import com.sendbird.calls.quickstart.groupcall.compose.data.PrefStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/** How long the logo is shown. */
private const val SPLASH_TIME_MS = 2_000L

/**
 * Shows the logo for a moment, then signs in with the user saved by the last sign-in and goes to the main screen.
 * If there is none or it fails, goes to the sign-in screen.
 */
@Composable
fun SplashScreen(
    onSignedIn: () -> Unit,
    onNotSignedIn: () -> Unit,
) {
    val currentOnSignedIn by rememberUpdatedState(onSignedIn)
    val currentOnNotSignedIn by rememberUpdatedState(onNotSignedIn)
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        delay(SPLASH_TIME_MS)
        if (signInWithSavedUser(context)) currentOnSignedIn() else currentOnNotSignedIn()
    }
    SplashContent()
}

private suspend fun signInWithSavedUser(context: Context): Boolean {
    // Still signed in, e.g. the app was reopened while a group call kept it running.
    if (RoomsManager.currentUser != null) return true
    val appId = PrefStore.appId ?: return false
    val userId = PrefStore.userId ?: return false
    if (!RoomsManager.init(context, appId)) return false
    return try {
        RoomsManager.authenticate(userId, PrefStore.accessToken)
        true
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        if (e is SendBirdException && e.code in refusedCredentials) {
            PrefStore.clearUser()
            Toast.makeText(context, "Sign in again with a valid user ID and access token.", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
        }
        false
    }
}

@Composable
private fun SplashContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo_horizontal_purple_300),
            contentDescription = null,
            // 100dp above the center line, as in the root sample.
            modifier = Modifier
                .padding(bottom = 100.dp)
                .size(width = 180.dp, height = 40.dp),
        )
    }
}

@Preview
@Composable
private fun SplashPreview() {
    SplashContent()
}

// Expired token, deactivated or missing user, invalid token, or revoked session.
// Keep the saved token on transient network errors.
private val refusedCredentials = setOf(400109, 400300, 400301, 400302, 400310)
