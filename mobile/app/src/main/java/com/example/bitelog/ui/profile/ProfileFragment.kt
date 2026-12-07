package com.example.bitelog.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bitelog.R
import com.example.bitelog.api.ApiClient
import com.example.bitelog.helper.TokenManager
import com.example.bitelog.ui.main.MainActivity
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = inflater.inflate(R.layout.fragment_profile, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val status = view.findViewById<TextView>(R.id.profileStatus)
        val name = view.findViewById<TextView>(R.id.profileName)
        val email = view.findViewById<TextView>(R.id.profileEmail)
        val avatar = view.findViewById<TextView>(R.id.profileAvatar)
        val logout = view.findViewById<Button>(R.id.profileLogout)
        val themeRow = view.findViewById<View>(R.id.themeRow)
        val themeSwitch = view.findViewById<SwitchCompat>(R.id.themeSwitch)
        val tokenManager = TokenManager(requireContext())

        // Set initial loading placeholders
        name.text = "Loading..."
        email.text = "Loading email..."
        status.text = "Loading profile..."

        // Setup theme switch based on saved TokenManager preference
        themeSwitch.isChecked = tokenManager.isDarkMode()

        themeSwitch.setOnCheckedChangeListener { _, isChecked ->
            tokenManager.saveDarkMode(isChecked)
            val requestedMode = if (isChecked) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
            if (AppCompatDelegate.getDefaultNightMode() != requestedMode) {
                AppCompatDelegate.setDefaultNightMode(requestedMode)
            }
        }
        themeRow.setOnClickListener { themeSwitch.isChecked = !themeSwitch.isChecked }
        view.findViewById<View>(R.id.manageFoodsRow).setOnClickListener {
            startActivity(Intent(requireContext(), FoodsActivity::class.java))
        }
        view.findViewById<View>(R.id.manageStallsRow).setOnClickListener {
            startActivity(Intent(requireContext(), StallsActivity::class.java))
        }

        logout.setOnClickListener {
            tokenManager.clearToken()
            startActivity(
                Intent(requireContext(), MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                },
            )
        }

        val token = tokenManager.getToken()
        if (token == null) {
            status.text = "You are not logged in"
            name.text = "Guest"
            email.text = "Not logged in"
            avatar.text = "G"
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = ApiClient.instance.getMe("Bearer $token")
                val user = response.body()?.user

                if (response.isSuccessful && user != null) {
                    name.text = user.name
                    email.text = user.email
                    status.text = "Account details"
                    avatar.text = user.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
                } else {
                    status.text = "Could not load profile"
                    name.text = "Unknown User"
                    email.text = "-"
                    avatar.text = "?"
                }
            } catch (error: Exception) {
                status.text = error.message ?: "Network error"
                name.text = "Error"
                email.text = "-"
                avatar.text = "?"
            }
        }
    }
}