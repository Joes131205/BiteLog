package com.example.bitelog

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.example.bitelog.helper.TokenManager

class BiteLogApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(
            if (TokenManager(this).isDarkMode()) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            },
        )
    }
}