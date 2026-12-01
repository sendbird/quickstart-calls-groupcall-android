package com.sendbird.calls.quickstart.groupcall.compose

import android.app.Application
import com.sendbird.calls.quickstart.groupcall.compose.data.PrefStore

class BaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PrefStore.init(this)
        // The Calls SDK is initialized on the sign-in screen, with the application ID the user enters.
    }
}
