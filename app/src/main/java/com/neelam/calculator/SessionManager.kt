package com.neelam.calculator

import android.content.Context
import android.content.SharedPreferences

/**
 * Handles persisting the logged-in state locally on the device.
 * No backend / network calls are involved — this only remembers
 * whether the user successfully signed in before, so they are not
 * asked to log in again every time the app is reopened, until they
 * explicitly log out.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_LOGGED_IN, value).apply()

    fun logout() {
        prefs.edit().putBoolean(KEY_LOGGED_IN, false).apply()
    }

    companion object {
        private const val PREF_NAME = "neelam_calculator_session"
        private const val KEY_LOGGED_IN = "is_logged_in"

        // Fixed, hard-coded credentials as specified by the app owner.
        // There is no backend/database; this is a simple local gate.
        const val VALID_USER_ID = "Neelam"
        const val VALID_PASSWORD = "Neelam143"
    }
}
