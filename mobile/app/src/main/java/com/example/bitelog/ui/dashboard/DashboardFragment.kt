package com.example.bitelog.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.bitelog.R
import com.example.bitelog.api.ApiClient
import com.example.bitelog.helper.TokenManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private lateinit var tvUsername: TextView
    private lateinit var tvStatEntries: TextView
    private lateinit var tvStatSpots: TextView
    private lateinit var tvStatSpent: TextView
    private lateinit var tvMostVisited: TextView
    private lateinit var tvRhythmDetail: TextView
    private lateinit var tvVisitCount: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = inflater.inflate(R.layout.fragment_dashboard, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.rvDashboardFoods)
        val status = view.findViewById<TextView>(R.id.dashboardStatus)
        val retryButton = view.findViewById<Button>(R.id.dashboardRetry)
        val addFirstButton = view.findViewById<Button>(R.id.dashboardAddFirst)
        tvUsername = view.findViewById<TextView>(R.id.tvUsername)
        tvStatEntries = view.findViewById<TextView>(R.id.tvStatEntries)
        tvStatSpots = view.findViewById<TextView>(R.id.tvStatSpots)
        tvStatSpent = view.findViewById<TextView>(R.id.tvStatSpent)
        tvMostVisited = view.findViewById<TextView>(R.id.tvMostVisited)
        tvRhythmDetail = view.findViewById<TextView>(R.id.tvRhythmDetail)
        tvVisitCount = view.findViewById<TextView>(R.id.tvVisitCount)

        val tokenManager = TokenManager(requireContext())
        val token = tokenManager.getToken()

        if (token == null) {
            status.text = "You are not logged in"
            tvUsername.text = "Hello, Guest!"
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = ApiClient.instance.getMe("Bearer $token")
                val user = response.body()?.user
                if (response.isSuccessful && user != null) {
                    val rawName = user.name
                    val displayName = if (rawName.contains("@")) rawName.substringBefore("@") else rawName
                    tvUsername.text = "Hello, ${displayName.replaceFirstChar { it.uppercase() }}!"
                } else {
                    tvUsername.text = "Hello, User!"
                }
            } catch (e: Exception) {
                tvUsername.text = "Hello!"
            }
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        retryButton.setOnClickListener {
            loadDashboardData(recyclerView, status, retryButton, addFirstButton)
        }
        addFirstButton.setOnClickListener {
            requireActivity()
                .findViewById<BottomNavigationView>(R.id.bottomNavigation)
                .selectedItemId = R.id.navigation_quick_add
        }
        loadDashboardData(recyclerView, status, retryButton, addFirstButton)
    }

    private fun loadDashboardData(
        recyclerView: RecyclerView,
        status: TextView,
        retryButton: Button,
        addFirstButton: Button,
    ) {
        val token = TokenManager(requireContext()).getToken()
        if (token == null) {
            status.text = "Please log in to view your foods"
            status.visibility = View.VISIBLE
            retryButton.visibility = View.GONE
            addFirstButton.visibility = View.GONE
            return
        }

        status.text = "Loading dashboard..."
        status.visibility = View.VISIBLE
        retryButton.visibility = View.GONE
        addFirstButton.visibility = View.GONE
        recyclerView.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val tokenStr = "Bearer $token"
                val foodsResponse = ApiClient.instance.getAllFoods(tokenStr)
                val stallsResponse = ApiClient.instance.getAllStalls(tokenStr)

                if (!foodsResponse.isSuccessful) {
                    status.text = "Could not load foods"
                    retryButton.visibility = View.VISIBLE
                    return@launch
                }

                val foods = foodsResponse.body()?.foods.orEmpty()
                val stalls = if (stallsResponse.isSuccessful) {
                    stallsResponse.body()?.stalls.orEmpty()
                } else {
                    emptyList()
                }

                // Calculate & set database stats
                tvStatEntries.text = foods.size.toString()
                tvStatSpots.text = stalls.size.toString()
                val totalSpent = foods.sumOf { it.price ?: 0.0 }
                tvStatSpent.text = "Rp${totalSpent.toInt()}"

                val stallNames = stalls.associate { stall -> stall.id to stall.name }
                val topVisit = foods
                    .mapNotNull { food -> food.stallId?.takeIf { it.isNotBlank() }?.let { it to food } }
                    .groupingBy { it.first }
                    .eachCount()
                    .maxByOrNull { it.value }

                if (topVisit != null) {
                    val visitName = stallNames[topVisit.key] ?: "Saved stall"
                    tvMostVisited.text = visitName
                    tvVisitCount.text = topVisit.value.toString()
                    tvRhythmDetail.text = if (topVisit.value == 1) {
                        "One logged visit"
                    } else {
                        "${topVisit.value} logged visits"
                    }
                } else {
                    tvMostVisited.text = "No visits yet"
                    tvVisitCount.text = "0"
                    tvRhythmDetail.text = "Your repeat places will appear here"
                }

                recyclerView.adapter = DashboardFoodAdapter(foods, stallNames)

                if (foods.isEmpty()) {
                    status.text = "Your food diary starts here.\nSave a favorite bite to begin."
                    status.visibility = View.VISIBLE
                    addFirstButton.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    status.visibility = View.GONE
                    retryButton.visibility = View.GONE
                    addFirstButton.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }
            } catch (error: Exception) {
                status.text = error.message ?: "Network error"
                retryButton.visibility = View.VISIBLE
                addFirstButton.visibility = View.GONE
            }
        }
    }
}