package com.sendbird.calls.quickstart.groupcall.compose.calls

import android.content.Context
import android.util.Log
import com.sendbird.calls.AuthenticateParams
import com.sendbird.calls.EnterParams
import com.sendbird.calls.Room
import com.sendbird.calls.RoomParams
import com.sendbird.calls.RoomType
import com.sendbird.calls.SendBirdCall
import com.sendbird.calls.User
import com.sendbird.calls.quickstart.groupcall.compose.service.RoomService
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

const val TAG = "GroupCallCompose"

/**
 * The single place where the app talks to the Sendbird Calls SDK ([SendBirdCall]) for initialization,
 * authentication and rooms. Controls of the room the user is in live in [RoomSession].
 *
 * The room the user is in is kept here ([activeRoom]) rather than in a screen, so that the group call continues
 * while the app is in the background. [RoomService] shows its notification.
 *
 * Every SDK call is marked with `// [Calls]`.
 */
object RoomsManager {
    private val scope = MainScope()
    private lateinit var appContext: Context

    /** Whether [init] has succeeded. Most SDK APIs throw if they are used before `SendBirdCall.init()`. */
    var isInitialized: Boolean = false
        private set

    private val _activeRoom = MutableStateFlow<RoomSession?>(null)

    /** The room the user is in, or `null`. */
    val activeRoom: StateFlow<RoomSession?> = _activeRoom.asStateFlow()

    /** The signed-in user, or `null` if no user is signed in. */
    val currentUser: User?
        get() = if (isInitialized) SendBirdCall.currentUser else null // [Calls]

    /** The application ID the SDK was initialized with. */
    val applicationId: String
        get() = SendBirdCall.applicationId // [Calls]

    val sdkVersion: String
        get() = SendBirdCall.getSdkVersion() // [Calls]

    /** Initializes the SDK with a Sendbird application ID. Returns `false` if it could not be initialized. */
    fun init(context: Context, appId: String): Boolean {
        appContext = context.applicationContext
        // [Calls] Initialize the SDK. Calling it again with another application ID switches the application.
        if (!SendBirdCall.init(appContext, appId)) {
            Log.e(TAG, "SendBirdCall.init() failed (appId: $appId)")
            return false
        }
        isInitialized = true
        return true
    }

    /**
     * Signs in a user of the application. [accessToken] is required only if the application
     * authenticates users with access tokens.
     */
    suspend fun authenticate(userId: String, accessToken: String?): User =
        suspendCancellableCoroutine { continuation ->
            // [Calls] Authenticate the user. Rooms can be created and entered only after this succeeds.
            val params = AuthenticateParams(userId).setAccessToken(accessToken)
            SendBirdCall.authenticate(params) { user, e ->
                when {
                    user != null -> continuation.resume(user)
                    else -> continuation.resumeWithException(e ?: IllegalStateException("authenticate() failed"))
                }
            }
        }

    /** Signs out the current user. */
    suspend fun deauthenticate() {
        suspendCancellableCoroutine { continuation ->
            // [Calls] Deauthenticate the user.
            SendBirdCall.deauthenticate { e ->
                if (e != null) Log.w(TAG, "deauthenticate() failed: ${e.message}")
                continuation.resume(Unit)
            }
        }
    }

    /** Creates a room for up to 6 participants with video. The creator still has to [enter] it. */
    suspend fun createRoom(): Room = suspendCancellableCoroutine { continuation ->
        // [Calls] SMALL_ROOM_FOR_VIDEO: up to 6 participants with audio and video.
        // LARGE_ROOM_FOR_AUDIO_ONLY: up to 100 participants with audio only.
        SendBirdCall.createRoom(RoomParams(RoomType.SMALL_ROOM_FOR_VIDEO)) { room, e ->
            if (room != null) continuation.resume(room) else continuation.resumeWithException(e ?: IllegalStateException("createRoom() failed"))
        }
    }

    /** Gets a room from the server by its ID, e.g. one shared by another user. */
    suspend fun fetchRoom(roomId: String): Room = suspendCancellableCoroutine { continuation ->
        // [Calls] Fetch the latest information of the room.
        SendBirdCall.fetchRoomById(roomId) { room, e ->
            if (room != null) continuation.resume(room) else continuation.resumeWithException(e ?: IllegalStateException("fetchRoomById() failed"))
        }
    }

    /** Returns a room that was created or fetched before. */
    fun getCachedRoom(roomId: String): Room? = SendBirdCall.getCachedRoomById(roomId) // [Calls]

    /**
     * Enters [room] with the microphone and camera turned on or off. Returns the session of the room, which
     * is kept as [activeRoom] until the user exits.
     */
    suspend fun enter(room: Room, isAudioEnabled: Boolean, isVideoEnabled: Boolean): RoomSession {
        suspendCancellableCoroutine { continuation ->
            // [Calls] Enter the room. Other participants get onRemoteParticipantEntered().
            val params = EnterParams()
                .setAudioEnabled(isAudioEnabled)
                .setVideoEnabled(isVideoEnabled)
            room.enter(params) { e ->
                if (e != null) continuation.resumeWithException(e) else continuation.resume(Unit)
            }
        }
        val session = RoomSession(room)
        _activeRoom.value = session
        RoomService.start(appContext)
        scope.launch {
            session.state.first { it.isExited }
            session.close()
            if (_activeRoom.value === session) _activeRoom.value = null
        }
        return session
    }
}
