package com.sendbird.calls.quickstart.groupcall.compose.ui.preview

import android.util.Log
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sendbird.calls.quickstart.groupcall.compose.calls.TAG

/**
 * Shows the front camera with CameraX before entering a room, so that the user can check how they look.
 * The camera is released as soon as this composable leaves the screen, before the Calls SDK opens it in the room.
 */
@Composable
fun CameraPreview(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProvider by produceState<ProcessCameraProvider?>(null) {
        value = ProcessCameraProvider.awaitInstance(context)
    }
    var surfaceRequest by remember { mutableStateOf<SurfaceRequest?>(null) }

    DisposableEffect(cameraProvider, lifecycleOwner) {
        val provider = cameraProvider ?: return@DisposableEffect onDispose {}
        val preview = Preview.Builder().build().apply {
            setSurfaceProvider { request -> surfaceRequest = request }
        }
        // Fails on a device without a front camera, e.g. an emulator without a camera. The preview then stays black.
        runCatching { provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview) }
            .onFailure { Log.w(TAG, "Camera preview failed: ${it.message}") }
        // Runs right away when the composable leaves, unlike the cleanup of a coroutine.
        onDispose { provider.unbind(preview) }
    }

    surfaceRequest?.let { request ->
        CameraXViewfinder(surfaceRequest = request, modifier = modifier)
    }
}
