package com.sendbird.calls.quickstart.groupcall.compose.ui.splash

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.calls.RoomsManager
import kotlinx.coroutines.delay

/** How long the logo is shown. */
private const val SPLASH_TIME_MS = 2_000L

/**
 * Shows the logo for a moment, then the sign-in screen as groupcall-kotlin does.
 * If a user is still signed in (the app was reopened while a group call kept it running), goes to the main screen.
 */
@Composable
fun SplashScreen(
    onSignedIn: () -> Unit,
    onNotSignedIn: () -> Unit,
) {
    val currentOnSignedIn by rememberUpdatedState(onSignedIn)
    val currentOnNotSignedIn by rememberUpdatedState(onNotSignedIn)
    LaunchedEffect(Unit) {
        delay(SPLASH_TIME_MS)
        if (RoomsManager.currentUser != null) currentOnSignedIn() else currentOnNotSignedIn()
    }
    SplashContent()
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
            // 100dp above the center line, as in groupcall-kotlin.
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
