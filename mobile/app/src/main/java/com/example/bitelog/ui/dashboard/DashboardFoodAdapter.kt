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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DashboardFoodAdapter(
    private val foods: List<Food>,
    private val stallNames: Map<String, String> = emptyMap(),
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private sealed class TimelineItem {
        data class DateHeader(val label: String, val entryCount: Int) : TimelineItem()
        data class FoodEntry(val food: Food) : TimelineItem()
    }

    private val timelineItems: List<TimelineItem>

    init {
        val sortedFoods = foods.sortedWith(compareByDescending { parseDate(it.createdAt)?.time ?: 0L })
        val grouped = sortedFoods.groupBy { dateKey(it.createdAt) }
        timelineItems = buildList {
            grouped.forEach { (key, entries) ->
                add(TimelineItem.DateHeader(formatDateHeader(key, entries), entries.size))
                entries.forEach { add(TimelineItem.FoodEntry(it)) }
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (timelineItems[position]) {
            is TimelineItem.DateHeader -> VIEW_DATE
            is TimelineItem.FoodEntry -> VIEW_FOOD
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_DATE) {
            DateViewHolder(inflater.inflate(R.layout.dashboard_timeline_header, parent, false))
        } else {
            FoodViewHolder(inflater.inflate(R.layout.dashboard_foods, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = timelineItems[position]) {
            is TimelineItem.DateHeader -> {
                val dateHolder = holder as DateViewHolder
                dateHolder.label.text = item.label
                dateHolder.count.text = "${item.entryCount} ${if (item.entryCount == 1) "bite" else "bites"}"
            }
            is TimelineItem.FoodEntry -> {
                val food = item.food
                val foodHolder = holder as FoodViewHolder
                foodHolder.foodName.text = food.name
                foodHolder.foodStall.text = food.stallId?.let { stallNames[it] } ?: "Saved food"
                foodHolder.foodDetails.text = food.price?.toInt()?.let { "Rp$it" } ?: "Price not added"
                foodHolder.foodRating.visibility = if (food.rating == null) View.GONE else View.VISIBLE
                if (food.rating != null) foodHolder.foodRating.text = "★ ${food.rating}"
                foodHolder.foodTime.text = formatTime(food.createdAt)

                if (!food.imageUrl.isNullOrEmpty()) {
                    try {
                        val uri = Uri.parse(food.imageUrl)
                        val inputStream = foodHolder.itemView.context.contentResolver.openInputStream(uri)
                        val bitmap = BitmapFactory.decodeStream(inputStream)
                        inputStream?.close()
                        if (bitmap != null) {
                            foodHolder.ivFoodImage.setImageBitmap(bitmap)
                            foodHolder.ivFoodImage.visibility = View.VISIBLE
                        } else {
                            foodHolder.ivFoodImage.visibility = View.GONE
                        }
                    } catch (_: Exception) {
                        foodHolder.ivFoodImage.visibility = View.GONE
                    }
                } else {
                    foodHolder.ivFoodImage.visibility = View.GONE
                }
            }
        }
    }

    override fun getItemCount(): Int = timelineItems.size

    private fun parseDate(value: String): Date? {
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
        )
        patterns.forEach { pattern ->
            try {
                val formatter = SimpleDateFormat(pattern, Locale.US)
                if (!pattern.endsWith("'Z'")) formatter.timeZone = java.util.TimeZone.getDefault()
                return formatter.parse(value)
            } catch (_: Exception) {
            }
        }
        return null
    }

    private fun dateKey(value: String): String {
        val date = parseDate(value) ?: return "unknown"
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
    }

    private fun formatDateHeader(key: String, entries: List<Food>): String {
        if (key == "unknown") return "Earlier"
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(key) ?: return "Earlier"
        val today = Calendar.getInstance()
        val target = Calendar.getInstance().apply { time = date }

        return when {
            sameDay(today, target) -> "Today"
            sameDay(addDays(today, -1), target) -> "Yesterday"
            else -> SimpleDateFormat("EEEE, MMM d", Locale.US).format(date)
        }
    }

    private fun formatTime(value: String): String {
        val date = parseDate(value) ?: return ""
        return SimpleDateFormat("HH:mm", Locale.US).format(date)
    }

    private fun sameDay(first: Calendar, second: Calendar): Boolean {
        return first.get(Calendar.YEAR) == second.get(Calendar.YEAR) &&
            first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR)
    }

    private fun addDays(source: Calendar, amount: Int): Calendar {
        return (source.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, amount) }
    }

    private class DateViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val label: TextView = view.findViewById(R.id.timelineDate)
        val count: TextView = view.findViewById(R.id.timelineCount)
    }

    class FoodViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val foodName: TextView = view.findViewById(R.id.foodName)
        val foodStall: TextView = view.findViewById(R.id.foodStall)
        val foodDetails: TextView = view.findViewById(R.id.foodDetails)
        val foodRating: TextView = view.findViewById(R.id.foodRating)
        val foodTime: TextView = view.findViewById(R.id.foodTime)
        val ivFoodImage: ImageView = view.findViewById(R.id.ivFoodImage)
    }

    companion object {
        private const val VIEW_DATE = 0
        private const val VIEW_FOOD = 1
    }
}