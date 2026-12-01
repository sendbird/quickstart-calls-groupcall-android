package com.sendbird.calls.quickstart.groupcall.compose.ui.navigation

import kotlinx.serialization.Serializable

/** Shows the logo for a moment when the app starts. */
@Serializable
data object SplashRoute

@Serializable
data object SignInRoute

/** The main screen with the Rooms and Settings tabs. */
@Serializable
data object HomeRoute

/** Camera and microphone check before entering [roomId]. */
@Serializable
data class PreviewRoute(val roomId: String)

/** The group call in [roomId]. [isNewlyCreated] shows the room ID to share when the room was just created. */
@Serializable
data class RoomRoute(val roomId: String, val isNewlyCreated: Boolean = false)

@Serializable
data class RoomInfoRoute(val roomId: String)

@Serializable
data class ParticipantListRoute(val roomId: String)
