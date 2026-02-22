package com.example.islamicapp.data

import android.content.Context
import android.content.SharedPreferences

class OnboardingPreferences(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun isOnboardingCompleted(): Boolean {
        return sharedPreferences.getBoolean(KEY_ONBOARDING_COMPLETED, false)
    }

    fun markOnboardingCompleted() {
        sharedPreferences.edit()
            .putBoolean(KEY_ONBOARDING_COMPLETED, true)
            .apply()
    }

    companion object {
        private const val PREFERENCES_NAME = "islamic_app_prefs"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    }
}
