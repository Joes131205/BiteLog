package com.example.bitelog.ui.profile

import android.text.InputType
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.bitelog.R
import com.example.bitelog.api.ApiClient
import com.example.bitelog.data.models.Food
import com.example.bitelog.data.models.Stall
import com.example.bitelog.data.requests.FoodRequest
import com.example.bitelog.helper.TokenManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class FoodsActivity : AppCompatActivity() {
    private lateinit var list: RecyclerView
    private lateinit var status: TextView
    private lateinit var retry: Button
    private var stalls: List<Stall> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_foods)

        val root = findViewById<View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.managementBack).setOnClickListener { finish() }
        list = findViewById(R.id.managementList)
        status = findViewById(R.id.managementStatus)
        retry = findViewById(R.id.managementRetry)
        list.layoutManager = LinearLayoutManager(this)
        retry.setOnClickListener { loadFoods() }
        loadFoods()
    }

    private fun loadFoods() {
        val token = TokenManager(this).getToken()
        if (token == null) {
            status.text = "Sign in to manage your foods."
            status.visibility = View.VISIBLE
            retry.visibility = View.GONE
            return
        }

        status.text = "Loading foods..."
        status.visibility = View.VISIBLE
        retry.visibility = View.GONE
        list.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val tokenHeader = "Bearer $token"
                val foodResponse = ApiClient.instance.getAllFoods(tokenHeader)
                if (!foodResponse.isSuccessful) throw IllegalStateException("Could not load foods")
                val foods = foodResponse.body()?.foods.orEmpty()
                stalls = ApiClient.instance.getAllStalls(tokenHeader).body()?.stalls.orEmpty()

                if (foods.isEmpty()) {
                    status.text = "No foods saved yet."
                    status.visibility = View.VISIBLE
                    return@launch
                }

                list.adapter = FoodAdapter(
                    foods = foods,
                    stallNames = stalls.associate { it.id to it.name },
                    onEdit = ::showEditDialog,
                    onDelete = ::confirmDelete,
                )
                status.visibility = View.GONE
                list.visibility = View.VISIBLE
            } catch (error: Exception) {
                status.text = error.message ?: "Network error"
                retry.visibility = View.VISIBLE
            }
        }
    }

    private fun confirmDelete(food: Food) {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Delete food?")
            .setMessage("Delete ${food.name}? This can't be undone.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete", null)
            .create()
        dialog.setOnShowListener {
            val deleteButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            deleteButton.setOnClickListener {
                val token = TokenManager(this).getToken()
                if (token == null) {
                    Toast.makeText(this, "Sign in to delete this food", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                deleteButton.isEnabled = false
                lifecycleScope.launch {
                    try {
                        val response = ApiClient.instance.deleteFood("Bearer $token", food.id)
                        if (!response.isSuccessful) throw IllegalStateException("Could not delete food")
                        dialog.dismiss()
                        Toast.makeText(this@FoodsActivity, "Food deleted", Toast.LENGTH_SHORT).show()
                        loadFoods()
                    } catch (error: Exception) {
                        Toast.makeText(this@FoodsActivity, error.message ?: "Could not delete food", Toast.LENGTH_LONG).show()
                    } finally {
                        if (dialog.isShowing) deleteButton.isEnabled = true
                    }
                }
            }
        }
        dialog.show()
    }

    private fun showEditDialog(food: Food) {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), 0)
        }
        val nameInput = addField(content, "Food name", food.name, InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)
        val stallPicker = Spinner(this)
        val stallNames = stalls.map { it.name }.ifEmpty { listOf("Keep current stall") }
        stallPicker.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, stallNames).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        val currentStallIndex = stalls.indexOfFirst { it.id == food.stallId }
        if (currentStallIndex >= 0) stallPicker.setSelection(currentStallIndex)
        content.addView(stallPicker, fieldLayoutParams())
        val priceInput = addField(content, "Price (optional)", food.price?.toString().orEmpty(), InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        val ratingInput = addField(content, "Rating 1-5 (optional)", food.rating?.toString().orEmpty(), InputType.TYPE_CLASS_NUMBER)
        val noteInput = addField(content, "Notes (optional)", food.note.orEmpty(), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE)
        noteInput.minLines = 2
        noteInput.gravity = android.view.Gravity.TOP

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit food")
            .setView(content)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = nameInput.text.toString().trim()
                val priceText = priceInput.text.toString().trim()
                val ratingText = ratingInput.text.toString().trim()
                val price = priceText.toDoubleOrNull()
                val rating = ratingText.toIntOrNull()
                if (name.isEmpty()) {
                    nameInput.error = "Food name is required"
                    return@setOnClickListener
                }
                if (priceText.isNotEmpty() && (price == null || price < 0)) {
                    priceInput.error = "Enter a valid price"
                    return@setOnClickListener
                }
                if (ratingText.isNotEmpty() && (rating == null || rating !in 1..5)) {
                    ratingInput.error = "Rating must be between 1 and 5"
                    return@setOnClickListener
                }

                val stallId = stalls.getOrNull(stallPicker.selectedItemPosition)?.id ?: food.stallId
                if (stallId.isNullOrBlank()) {
                    Toast.makeText(this@FoodsActivity, "Select a valid stall", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val token = TokenManager(this@FoodsActivity).getToken()
                if (token == null) {
                    Toast.makeText(this@FoodsActivity, "Sign in to update this food", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                saveButton.isEnabled = false
                lifecycleScope.launch {
                    try {
                        val response = ApiClient.instance.updateFood(
                            token = "Bearer $token",
                            id = food.id,
                            request = FoodRequest(
                                stallId = stallId,
                                name = name,
                                note = noteInput.text.toString().trim().ifEmpty { null },
                                price = price,
                                rating = rating,
                                imageUrl = food.imageUrl,
                            ),
                        )
                        if (!response.isSuccessful) throw IllegalStateException("Could not update food")
                        dialog.dismiss()
                        loadFoods()
                    } catch (error: Exception) {
                        Toast.makeText(this@FoodsActivity, error.message ?: "Could not update food", Toast.LENGTH_LONG).show()
                    } finally {
                        if (dialog.isShowing) saveButton.isEnabled = true
                    }
                }
            }
        }
        dialog.show()
    }

    private fun addField(parent: LinearLayout, hint: String, value: String, inputType: Int): EditText {
        return EditText(this).apply {
            this.hint = hint
            setText(value)
            this.inputType = inputType
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = getDrawable(R.drawable.bg_edit_text)
            setTextColor(getColor(R.color.earth_brown))
            setHintTextColor(getColor(R.color.muted_text))
            parent.addView(this, fieldLayoutParams())
        }
    }

    private fun fieldLayoutParams() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
    ).apply {
        bottomMargin = dp(10)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private class FoodAdapter(
        private val foods: List<Food>,
        private val stallNames: Map<String, String>,
        private val onEdit: (Food) -> Unit,
        private val onDelete: (Food) -> Unit,
    ) : RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_management, parent, false)
            return FoodViewHolder(view)
        }

        override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
            val food = foods[position]
            holder.title.text = food.name
            holder.subtitle.text = food.stallId?.let { stallNames[it] } ?: "Saved food"
            val price = food.price?.toInt()?.let { "Rp$it" } ?: "No price"
            val rating = food.rating?.let { "Rating $it/5" } ?: "Unrated"
            holder.detail.text = "$price  |  $rating"
            holder.edit.setOnClickListener { onEdit(food) }
            holder.delete.setOnClickListener { onDelete(food) }
        }

        override fun getItemCount(): Int = foods.size

        private class FoodViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val title: TextView = view.findViewById(R.id.managementItemTitle)
            val subtitle: TextView = view.findViewById(R.id.managementItemSubtitle)
            val detail: TextView = view.findViewById(R.id.managementItemDetail)
            val edit: Button = view.findViewById(R.id.managementEdit)
            val delete: Button = view.findViewById(R.id.managementDelete)
        }
    }
}