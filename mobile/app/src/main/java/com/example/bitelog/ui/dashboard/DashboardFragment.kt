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
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {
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

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        retryButton.setOnClickListener { loadFoods(recyclerView, status, retryButton) }
        loadFoods(recyclerView, status, retryButton)
    }

    private fun loadFoods(
        recyclerView: RecyclerView,
        status: TextView,
        retryButton: Button,
    ) {
        val token = TokenManager(requireContext()).getToken()
        if (token == null) {
            status.text = "Please log in to view your foods"
            status.visibility = View.VISIBLE
            retryButton.visibility = View.GONE
            return
        }

        status.text = "Loading foods..."
        status.visibility = View.VISIBLE
        retryButton.visibility = View.GONE
        recyclerView.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = ApiClient.instance.getAllFoods("Bearer $token")
                if (!response.isSuccessful) {
                    status.text = "Could not load foods"
                    retryButton.visibility = View.VISIBLE
                    return@launch
                }

                val foods = response.body()?.foods.orEmpty()
                recyclerView.adapter = DashboardFoodAdapter(foods)

                if (foods.isEmpty()) {
                    status.text = "No foods logged yet"
                    recyclerView.visibility = View.GONE
                } else {
                    status.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }
            } catch (error: Exception) {
                status.text = error.message ?: "Network error"
                retryButton.visibility = View.VISIBLE
            }
        }
    }
}
