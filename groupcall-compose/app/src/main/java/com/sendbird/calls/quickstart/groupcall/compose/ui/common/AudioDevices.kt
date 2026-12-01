package com.sendbird.calls.quickstart.groupcall.compose.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.sendbird.calls.AudioDevice
import com.sendbird.calls.quickstart.groupcall.compose.R

@StringRes
fun AudioDevice.toStringRes(): Int = when (this) {
    AudioDevice.EARPIECE -> R.string.audio_device_earpiece
    AudioDevice.SPEAKERPHONE -> R.string.audio_device_speakerphone
    AudioDevice.WIRED_HEADSET -> R.string.audio_device_wired_headset
    AudioDevice.BLUETOOTH -> R.string.audio_device_bluetooth
}

/**
 * The icon of the audio device button in the room header. The images are the same as in groupcall-kotlin,
 * which has no earpiece image and shows the Bluetooth one for the earpiece too.
 */
@DrawableRes
fun AudioDevice?.icon(): Int = when (this) {
    AudioDevice.SPEAKERPHONE, null -> R.drawable.icon_speaker
    AudioDevice.WIRED_HEADSET -> R.drawable.icon_headset_white
    AudioDevice.EARPIECE, AudioDevice.BLUETOOTH -> R.drawable.icon_bluetooth_white
}
