package com.example.bitelog.ui.main

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.bitelog.R
import com.example.bitelog.ui.auth.LoginActivity
import com.example.bitelog.ui.auth.RegisterActivity

class MainActivity : AppCompatActivity() {
    private lateinit var btnGoToLogin: Button
    private lateinit var btnGoToRegister: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnGoToLogin = findViewById(R.id.btnGoToLogin)
        btnGoToRegister = findViewById(R.id.btnGoToRegister)

        btnGoToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        btnGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}