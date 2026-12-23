package com.sendbird.calls.quickstart.groupcall.util

import android.content.Context
import android.content.SharedPreferences

private const val SHARED_PREFERENCES_FILE_NAME = "sendbird_groupcall"
private const val PREF_KEY_USER_ID = "pref_key_user_id"
private const val PREF_KEY_ACCESS_TOKEN = "pref_key_access_token"
private const val PREF_KEY_APP_ID = "pref_key_app_id"

object SharedPreferencesManager {
    lateinit var prefs: SharedPreferences

    var appId: String? = null
        get() = prefs.getString(PREF_KEY_APP_ID, null)
        set(value) {
            if (value.isNullOrEmpty()) {
                return
            }

            prefs.edit().putString(PREF_KEY_APP_ID, value).apply()
            field = value
        }

    var userId: String? = null
        get() = prefs.getString(PREF_KEY_USER_ID, null)
        set(value) {
            if (value.isNullOrEmpty()) {
                return
            }

            prefs.edit().putString(PREF_KEY_USER_ID, value).apply()
            field = value
        }

    /**
     * The access token entered on the sign-in screen. The sample saves it to sign in again after the app restarts,
     * because it has no server. In production, your app must get the token of the signed-in user from your own
     * server, which issues it with the Platform API, and get a new one when it expires.
     */
    var accessToken: String?
        get() = prefs.getString(PREF_KEY_ACCESS_TOKEN, null)
        set(value) {
            // A user who signs in without a token must not keep the token of the last user.
            prefs.edit().putString(PREF_KEY_ACCESS_TOKEN, value?.ifEmpty { null }).apply()
        }

    /** Forgets the user, so that the app shows the sign-in screen on the next launch. */
    fun clearUser() {
        prefs.edit()
            .remove(PREF_KEY_APP_ID)
            .remove(PREF_KEY_USER_ID)
            .remove(PREF_KEY_ACCESS_TOKEN)
            .apply()
    }

    fun init(context: Context) {
        prefs = context.getSharedPreferences(SHARED_PREFERENCES_FILE_NAME, 0)
    }
}
