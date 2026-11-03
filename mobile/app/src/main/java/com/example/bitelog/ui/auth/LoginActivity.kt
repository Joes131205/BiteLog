package com.example.bitelog.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.bitelog.R
import com.example.bitelog.api.ApiClient
import com.example.bitelog.data.requests.LoginRequest
import com.example.bitelog.helper.TokenManager
import com.example.bitelog.ui.home.HomeActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegisterLink: TextView
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegisterLink = findViewById(R.id.tvRegisterLink)
        tokenManager = TokenManager(this)

        if (tokenManager.getToken() != null)
        {
            startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
            finish()
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty()) {
                etEmail.error = "Email is required"
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                etPassword.error = "Password is required"
                return@setOnClickListener
            }

            btnLogin.isEnabled = false
            btnLogin.text = "Logging in..."

            lifecycleScope.launch {
                try {
                    val response = ApiClient.instance.login(
                        LoginRequest(email = email, password = password),
                    )

                    if (response.isSuccessful) {
                        val token = response.body()?.token
                        if (token != null) {
                            tokenManager.saveToken(token)
                            startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(
                                this@LoginActivity,
                                "Login response did not contain a token",
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            response.errorBody()?.string() ?: "Login failed",
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                } catch (error: Exception) {
                    Toast.makeText(
                        this@LoginActivity,
                        error.message ?: "Network error",
                        Toast.LENGTH_LONG,
                    ).show()
                } finally {
                    btnLogin.isEnabled = true            
                    btnLogin.text = "Login"

                }
            }
        }

        tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
        }
    }
}