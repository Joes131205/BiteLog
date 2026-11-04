package com.example.bitelog.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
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
        val logout = view.findViewById<Button>(R.id.profileLogout)
        val tokenManager = TokenManager(requireContext())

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
                } else {
                    status.text = "Could not load profile"
                }
            } catch (error: Exception) {
                status.text = error.message ?: "Network error"
            }
        }
    }
}