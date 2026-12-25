package com.sendbird.calls.quickstart.groupcall.compose.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Keeps the sign-in information so that the app can sign in again automatically on the next launch.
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

    /**
     * The access token entered on the sign-in screen. The sample saves it to sign in again after the app restarts,
     * because it has no server. In production, your app must get the token of the signed-in user from your own
     * server, which issues it with the Platform API, and get a new one when it expires.
     */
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
