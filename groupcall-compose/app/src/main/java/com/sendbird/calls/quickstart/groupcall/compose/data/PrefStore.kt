package com.sendbird.calls.quickstart.groupcall.compose.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Keeps the sign-in information to fill in the sign-in screen on the next launch.
 */
object PrefStore {
    private const val PREF_NAME = "sendbird_groupcall_compose"
    private const val KEY_APP_ID = "app_id"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_ACCESS_TOKEN = "access_token"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    var appId: String?
        get() = prefs.getString(KEY_APP_ID, null)
        set(value) = prefs.edit { putString(KEY_APP_ID, value) }

    var userId: String?
        get() = prefs.getString(KEY_USER_ID, null)
        set(value) = prefs.edit { putString(KEY_USER_ID, value) }

    var accessToken: String?
        get() = prefs.getString(KEY_ACCESS_TOKEN, null)
        set(value) = prefs.edit { putString(KEY_ACCESS_TOKEN, value) }

    fun clearUser() {
        prefs.edit {
            remove(KEY_USER_ID)
            remove(KEY_ACCESS_TOKEN)
        }
    }
}
