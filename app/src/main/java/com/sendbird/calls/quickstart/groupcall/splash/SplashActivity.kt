package com.sendbird.calls.quickstart.groupcall.splash

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import com.sendbird.calls.AuthenticateParams
import com.sendbird.calls.SendBirdCall
import com.sendbird.calls.SendBirdException
import com.sendbird.calls.User
import com.sendbird.calls.handler.AuthenticateHandler
import com.sendbird.calls.quickstart.groupcall.R
import com.sendbird.calls.quickstart.groupcall.main.MainActivity
import com.sendbird.calls.quickstart.groupcall.signin.SignInActivity
import com.sendbird.calls.quickstart.groupcall.util.BaseActivity
import com.sendbird.calls.quickstart.groupcall.util.SharedPreferencesManager
import java.util.*

class SplashActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Timer().schedule(object : TimerTask() {
            override fun run() {
                runOnUiThread { signInWithSavedUser() }
            }
        }, SPLASH_INTERVAL)
    }

    /** Signs in with the user saved by the last sign-in. Opens the sign-in screen if there is none or it fails. */
    private fun signInWithSavedUser() {
        val appId = SharedPreferencesManager.appId
        val userId = SharedPreferencesManager.userId
        if (appId == null || userId == null || !SendBirdCall.init(applicationContext, appId)) {
            open(SignInActivity::class.java)
            return
        }
        if (SendBirdCall.currentUser != null) {
            open(MainActivity::class.java)
            return
        }

        val params = AuthenticateParams(userId).setAccessToken(SharedPreferencesManager.accessToken)
        SendBirdCall.authenticate(params, object : AuthenticateHandler {
            override fun onResult(user: User?, e: SendBirdException?) {
                if (e != null) {
                    if (e.code in refusedCredentials) {
                        SharedPreferencesManager.clearUser()
                        Toast.makeText(applicationContext, "Sign in again with a valid user ID and access token.", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(applicationContext, e.message, Toast.LENGTH_SHORT).show()
                    }
                    open(SignInActivity::class.java)
                } else {
                    open(MainActivity::class.java)
                }
            }
        })
    }

    private fun open(activity: Class<out Activity>) {
        if (isFinishing || isDestroyed) return
        startActivity(Intent(this, activity))
        finish()
    }

    companion object {
        const val SPLASH_INTERVAL = 2000L
    }
}

// Expired token, deactivated or missing user, invalid token, or revoked session.
// Keep the saved token on transient network errors.
private val refusedCredentials = setOf(400109, 400300, 400301, 400302, 400310)
