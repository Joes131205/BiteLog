package com.example.bitelog.ui.dashboard

import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.bitelog.R
import com.example.bitelog.data.models.Food

class DashboardFoodAdapter(
    private val foods: List<Food>,
    private val stallNames: Map<String, String> = emptyMap(),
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
        holder.foodStall.text = stallNames[food.stallId] ?: "Saved food"
        holder.foodDetails.text = food.price?.toInt()?.let { "Rp$it" } ?: "Price not added"
        holder.foodRating.visibility = if (food.rating == null) View.GONE else View.VISIBLE
        if (food.rating != null) holder.foodRating.text = "★ ${food.rating}"

        if (!food.imageUrl.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(food.imageUrl)
                val inputStream = holder.itemView.context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                if (bitmap != null) {
                    holder.ivFoodImage.setImageBitmap(bitmap)
                    holder.ivFoodImage.visibility = View.VISIBLE
                } else {
                    holder.ivFoodImage.visibility = View.GONE
                }
            } catch (_: Exception) {
                holder.ivFoodImage.visibility = View.GONE
            }
        } else {
            holder.ivFoodImage.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int {
        return foods.size
    }

    class DashboardFoodHolder(view: View) : RecyclerView.ViewHolder(view) {
        val foodName: TextView = view.findViewById(R.id.foodName)
        val foodStall: TextView = view.findViewById(R.id.foodStall)
        val foodDetails: TextView = view.findViewById(R.id.foodDetails)
        val foodRating: TextView = view.findViewById(R.id.foodRating)
        val ivFoodImage: ImageView = view.findViewById(R.id.ivFoodImage)
    }
}