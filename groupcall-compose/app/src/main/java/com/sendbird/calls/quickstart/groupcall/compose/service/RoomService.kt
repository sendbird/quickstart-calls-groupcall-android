package com.sendbird.calls.quickstart.groupcall.compose.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.sendbird.calls.quickstart.groupcall.compose.MainActivity
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.calls.RoomsManager
import com.sendbird.calls.quickstart.groupcall.compose.calls.TAG
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * A foreground service that keeps the group call in [RoomsManager.activeRoom] running while the app is in the
 * background, with an ongoing notification in the same layout as the groupcall-kotlin sample: "Sendbird GroupCall"
 * as the title and "In a group call" as the text. Tapping it opens the room. It stops itself when the user leaves
 * the room.
 */
class RoomService : Service() {
    private val scope = MainScope()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        scope.launch {
            RoomsManager.activeRoom.collect { session -> if (session == null) stop() }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // A service started with startForegroundService() must call startForeground() right away.
        try {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, buildNotification(), foregroundServiceType())
        } catch (e: Exception) {
            Log.w(TAG, "startForeground() failed: ${e.message}")
        }
        if (RoomsManager.activeRoom.value == null) stop()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    /** The microphone type, plus the camera type if the user allowed the camera. */
    private fun foregroundServiceType(): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return 0
        var type = ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            type = type or ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
        }
        return type
    }

    private fun buildNotification() = run {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL_ID, getString(R.string.groupcall_app_name), NotificationManager.IMPORTANCE_LOW)
            )
        }
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.groupcall_app_name))
            .setContentText(getString(R.string.room_service_notification_text))
            .setSmallIcon(R.mipmap.ic_launcher) // The same image as ic_sendbird of groupcall-kotlin
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setContentIntent(open)
            .build()
    }

    private fun stop() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "group_calls"

        fun start(context: Context) {
            try {
                ContextCompat.startForegroundService(context, Intent(context, RoomService::class.java))
            } catch (e: Exception) {
                Log.w(TAG, "Could not start RoomService: ${e.message}")
            }
        }
    }
}
