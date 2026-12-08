package com.sendbird.calls.quickstart.groupcall.compose.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sendbird.calls.quickstart.groupcall.compose.calls.RoomsManager
import com.sendbird.calls.quickstart.groupcall.compose.ui.home.HomeScreen
import com.sendbird.calls.quickstart.groupcall.compose.ui.preview.PreviewScreen
import com.sendbird.calls.quickstart.groupcall.compose.ui.room.ParticipantListScreen
import com.sendbird.calls.quickstart.groupcall.compose.ui.room.RoomInfoScreen
import com.sendbird.calls.quickstart.groupcall.compose.ui.room.RoomScreen
import com.sendbird.calls.quickstart.groupcall.compose.ui.signin.SignInScreen
import com.sendbird.calls.quickstart.groupcall.compose.ui.splash.SplashScreen

/** Set on the Home entry when entering a room from the preview failed. The Rooms tab shows it in a dialog. */
const val ENTER_ERROR_KEY = "enter_error"

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = SplashRoute) {
        composable<SplashRoute> {
            SplashScreen(
                onSignedIn = {
                    navController.navigateAndClearBackStack(HomeRoute)
                    // Return to the room the user is still in, e.g. after the app was removed from the recent apps
                    // while RoomService kept the group call running.
                    RoomsManager.activeRoom.value
                        ?.takeUnless { it.state.value.isExited }
                        ?.let { navController.navigate(RoomRoute(it.roomId)) }
                },
                onNotSignedIn = { navController.navigateAndClearBackStack(SignInRoute) },
            )
        }
        composable<SignInRoute> {
            SignInScreen(onSignedIn = { navController.navigateAndClearBackStack(HomeRoute) })
        }
        composable<HomeRoute> { entry ->
            val enterError by entry.savedStateHandle.getStateFlow<String?>(ENTER_ERROR_KEY, null)
                .collectAsStateWithLifecycle()
            HomeScreen(
                enterError = enterError,
                onEnterErrorShown = { entry.savedStateHandle[ENTER_ERROR_KEY] = null },
                onOpenPreview = { roomId -> navController.navigate(PreviewRoute(roomId)) },
                onEnteredNewRoom = { roomId -> navController.navigate(RoomRoute(roomId, isNewlyCreated = true)) },
                onSignedOut = { navController.navigateAndClearBackStack(SignInRoute) },
            )
        }
        composable<PreviewRoute> {
            PreviewScreen(
                onEntered = { roomId ->
                    navController.navigate(RoomRoute(roomId)) {
                        popUpTo<PreviewRoute> { inclusive = true }
                    }
                },
                onEnterFailed = { message ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(ENTER_ERROR_KEY, message)
                    navController.popBackStack()
                },
                onClose = { navController.popBackStack() },
            )
        }
        composable<RoomRoute> {
            RoomScreen(
                onRoomInfo = { roomId -> navController.navigate(RoomInfoRoute(roomId)) },
                onParticipants = { roomId -> navController.navigate(ParticipantListRoute(roomId)) },
                onExited = { navController.popBackStack<HomeRoute>(inclusive = false) },
            )
        }
        composable<RoomInfoRoute> {
            RoomInfoScreen(onBack = { navController.popBackStack() })
        }
        composable<ParticipantListRoute> {
            ParticipantListScreen(onClose = { navController.popBackStack() })
        }
    }
}

/** Navigates to [route] and removes every other screen, like starting an activity and finishing the current ones. */
private fun <T : Any> NavController.navigateAndClearBackStack(route: T) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
    }
}
