package com.sendbird.calls.quickstart.groupcall.compose.ui.common

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.sendbird.calls.quickstart.groupcall.compose.R

/**
 * Runtime permissions needed for group calls: RECORD_AUDIO and CAMERA.
 * BLUETOOTH_CONNECT lets the SDK route audio to Bluetooth headsets on Android 12 or higher, and
 * POST_NOTIFICATIONS shows the ongoing group call notification on Android 13 or higher.
 */
object CallPermissions {
    private val mandatory = listOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)

    val requested: List<String> = buildList {
        addAll(mandatory)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(Manifest.permission.BLUETOOTH_CONNECT)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
    }

    fun hasMandatory(context: Context): Boolean =
        mandatory.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
}

/**
 * Returns a function that runs an action after making sure the group call permissions are granted.
 */
@Composable
fun rememberWithCallPermissions(): (action: () -> Unit) -> Unit {
    val context = LocalContext.current
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        val action = pending ?: return@rememberLauncherForActivityResult
        pending = null
        if (CallPermissions.hasMandatory(context)) {
            action()
        } else {
            Toast.makeText(context, R.string.permissions_denied, Toast.LENGTH_SHORT).show()
        }
    }
    return remember(launcher) {
        { action ->
            if (CallPermissions.hasMandatory(context)) {
                action()
            } else {
                pending = action
                launcher.launch(CallPermissions.requested.toTypedArray())
            }
        }
    }
}

/** Asks once for the group call permissions when the main screen opens, as groupcall-kotlin does. */
@Composable
fun RequestPermissionsOnce() {
    var asked by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}
    LaunchedEffect(Unit) {
        if (asked) return@LaunchedEffect
        asked = true
        val denied = CallPermissions.requested.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (denied.isNotEmpty()) launcher.launch(denied.toTypedArray())
    }
}
