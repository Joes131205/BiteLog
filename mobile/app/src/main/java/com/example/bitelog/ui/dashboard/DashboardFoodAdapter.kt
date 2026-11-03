package com.example.bitelog.ui.dashboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.bitelog.R
import com.example.bitelog.data.models.Food

class DashboardFoodAdapter(
    private val foods: List<Food>,
) : RecyclerView.Adapter<DashboardFoodAdapter.DashboardFoodHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): DashboardFoodHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.dashboard_foods, parent, false)

        return DashboardFoodHolder(view)
    }

    override fun onBindViewHolder(
        holder: DashboardFoodHolder,
        position: Int,
    ) {
        val food = foods[position]

        holder.foodName.text = food.name
        holder.foodDetails.text = "Price: ${food.price ?: "N/A"}"
        holder.foodRating.text = "Rating: ${food.rating ?: "Not rated"}"
    }

    override fun getItemCount(): Int {
        return foods.size
    }

    class DashboardFoodHolder(view: View) : RecyclerView.ViewHolder(view) {
        val foodName: TextView = view.findViewById(R.id.foodName)
        val foodDetails: TextView = view.findViewById(R.id.foodDetails)
        val foodRating: TextView = view.findViewById(R.id.foodRating)
    }

}