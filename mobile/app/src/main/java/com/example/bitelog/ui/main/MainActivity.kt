package com.example.bitelog.ui.main

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.bitelog.R
import com.example.bitelog.helper.TokenManager
import com.example.bitelog.ui.auth.LoginActivity
import com.example.bitelog.ui.auth.RegisterActivity
import com.example.bitelog.ui.home.HomeActivity

class MainActivity : AppCompatActivity() {
    private lateinit var btnGetStarted: Button
    private lateinit var tvHaveAccount: TextView
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tokenManager = TokenManager(this)

        // Apply saved theme preference
        if (tokenManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        // Automatically redirect user to dashboard if already logged in
        if (tokenManager.getToken() != null) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        btnGetStarted = findViewById(R.id.btnGetStarted)
        tvHaveAccount = findViewById(R.id.tvHaveAccount)

        btnGetStarted.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        tvHaveAccount.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}