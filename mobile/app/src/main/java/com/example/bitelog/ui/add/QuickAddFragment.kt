package com.example.bitelog.ui.add

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bitelog.R
import com.example.bitelog.api.ApiClient
import com.example.bitelog.data.models.Food
import com.example.bitelog.data.models.Stall
import com.example.bitelog.data.requests.FoodRequest
import com.example.bitelog.data.requests.StallRequest
import com.example.bitelog.helper.TokenManager
import com.example.bitelog.ui.dashboard.DashboardFoodAdapter
import kotlinx.coroutines.launch

class QuickAddFragment : Fragment() {
    private var selectedImageUri: Uri? = null
    private lateinit var tvPhotoLabel: TextView
    private lateinit var tvPhotoHint: TextView
    private lateinit var photoGlyph: ImageView
    private lateinit var photoPreview: ImageView

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                requireContext().contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            selectedImageUri = uri
            photoPreview.setImageURI(uri)
            photoPreview.visibility = View.VISIBLE
            photoGlyph.visibility = View.GONE
            tvPhotoLabel.text = "Photo selected"
            tvPhotoHint.text = "Tap to change"
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_quick_add, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)



        val stallNameInput = view.findViewById<EditText>(R.id.quickAddStallName)
        val foodNameInput = view.findViewById<EditText>(R.id.quickAddFoodName)
        val priceInput = view.findViewById<EditText>(R.id.quickAddPrice)
        val ratingInput = view.findViewById<EditText>(R.id.quickAddRating)
        val noteInput = view.findViewById<EditText>(R.id.quickAddNote)
        val newStallHint = view.findViewById<TextView>(R.id.quickAddNewStallHint)
        val cardAddPhoto = view.findViewById<View>(R.id.cardAddPhoto)
        photoGlyph = view.findViewById(R.id.ivPhotoGlyph)
        photoPreview = view.findViewById(R.id.ivPhotoPreview)
        tvPhotoLabel = view.findViewById<TextView>(R.id.tvPhotoLabel)
        tvPhotoHint = view.findViewById(R.id.tvPhotoHint)
        val submitButton = view.findViewById<Button>(R.id.quickAddSubmit)
        val stallPicker = view.findViewById<Spinner>(R.id.spStallPicker)
        val foodPicker = view.findViewById<Spinner>(R.id.spFoodPicker)
        val newFoodHint = view.findViewById<TextView>(R.id.quickAddNewFoodHint)
        var availableStalls = emptyList<Stall>()
        var availableFoods = emptyList<Food>()
        val stallAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            mutableListOf("Select a stall"),
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        stallPicker.adapter = stallAdapter
        val foodAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            mutableListOf("Select a dish"),
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        foodPicker.adapter = foodAdapter
        var selectedStallId: String? = null
        var addingNewStall = false
        var addingNewFood = false
        stallNameInput.visibility = View.GONE
        newStallHint.visibility = View.GONE
        foodNameInput.visibility = View.GONE
        newFoodHint.visibility = View.GONE
        stallPicker.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, item: View?, position: Int, id: Long) {
                selectedStallId = availableStalls.getOrNull(position - 1)?.id
                addingNewStall = position == availableStalls.size + 1
                val showNewStallInput = addingNewStall
                stallNameInput.visibility = if (showNewStallInput) View.VISIBLE else View.GONE
                newStallHint.visibility = if (showNewStallInput) View.VISIBLE else View.GONE
                if (!showNewStallInput) stallNameInput.text.clear()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedStallId = null
                addingNewStall = false
                stallNameInput.visibility = View.GONE
                newStallHint.visibility = View.GONE
            }
        }

        foodPicker.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, item: View?, position: Int, id: Long) {
                val selectedFood = availableFoods.getOrNull(position - 1)
                addingNewFood = position == availableFoods.size + 1

                if (selectedFood != null) {
                    foodNameInput.setText(selectedFood.name)
                    priceInput.setText(selectedFood.price?.toString().orEmpty())
                    ratingInput.setText(selectedFood.rating?.toString().orEmpty())
                    noteInput.setText(selectedFood.note.orEmpty())
                    foodNameInput.visibility = View.GONE
                    newFoodHint.visibility = View.GONE
                } else {
                    val showNewFoodInput = addingNewFood
                    foodNameInput.visibility = if (showNewFoodInput) View.VISIBLE else View.GONE
                    newFoodHint.visibility = if (showNewFoodInput) View.VISIBLE else View.GONE
                    if (showNewFoodInput) {
                        foodNameInput.text.clear()
                        foodNameInput.requestFocus()
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                addingNewFood = false
                foodNameInput.visibility = View.GONE
                newFoodHint.visibility = View.GONE
            }
        }

        val tokenManager = TokenManager(requireContext())
        val token = tokenManager.getToken()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                if (token == null) {
                    Toast.makeText(requireContext(), "Please log in first", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val tokenStr = "Bearer $token"
                val stallsResponse = ApiClient.instance.getAllStalls(tokenStr)
                if (!stallsResponse.isSuccessful) {
                    throw IllegalStateException("Could not load stalls")
                }
                availableStalls = stallsResponse.body()?.stalls.orEmpty()
                stallAdapter.addAll(availableStalls.map { it.name } + "Add a new stall...")

                val foodsResponse = ApiClient.instance.getAllFoods(tokenStr)
                if (foodsResponse.isSuccessful) {
                    availableFoods = foodsResponse.body()?.foods
                        .orEmpty()
                        .distinctBy { it.name.trim().lowercase() }
                    foodAdapter.addAll(availableFoods.map { it.name } + "Add a new dish...")
                }
            } catch (error: Exception) {
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Could not load stalls",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }

        cardAddPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        submitButton.setOnClickListener {
            val stallName = stallNameInput.text.toString().trim()
            val foodName = foodNameInput.text.toString().trim()
            val priceText = priceInput.text.toString().trim()
            val ratingText = ratingInput.text.toString().trim()
            val note = noteInput.text.toString().trim().ifEmpty { null }
            val imageUrl = selectedImageUri?.toString()

            if (foodName.isEmpty()) {
                foodNameInput.error = "Food name is required"
                return@setOnClickListener
            }

            val price = priceText.toDoubleOrNull()
            if (priceText.isNotEmpty() && (price == null || price < 0)) {
                priceInput.error = "Enter a valid price"
                return@setOnClickListener
            }

            val rating = ratingText.toIntOrNull()
            if (ratingText.isNotEmpty() && (rating == null || rating !in 1..5)) {
                ratingInput.error = "Rating must be between 1 and 5"
                return@setOnClickListener
            }

            if (selectedStallId == null && !addingNewStall) {
                Toast.makeText(requireContext(), "Select a stall", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (addingNewStall && stallName.isEmpty()) {
                stallNameInput.error = "Stall name is required"
                return@setOnClickListener
            }

            val token = TokenManager(requireContext()).getToken()
            if (token == null) {
                Toast.makeText(requireContext(), "Please log first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            submitButton.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val stallId = selectedStallId ?: resolveStallId("Bearer $token", stallName)

                    val response = ApiClient.instance.createFood(
                        token = "Bearer $token",
                        request = FoodRequest(
                            stallId = stallId,
                            name = foodName,
                            note = note,
                            price = price,
                            rating = rating,
                            imageUrl = imageUrl,
                        ),
                    )

                    if (response.isSuccessful) {
                        Toast.makeText(
                            requireContext(),
                            "Food saved",
                            Toast.LENGTH_SHORT,
                        ).show()
                        selectedImageUri = null
                        photoPreview.setImageDrawable(null)
                        photoPreview.visibility = View.GONE
                        photoGlyph.visibility = View.VISIBLE
                        tvPhotoLabel.text = "Add a photo"
                        tvPhotoHint.text = "Optional - Tap to choose"
                        stallPicker.setSelection(0)
                        foodPicker.setSelection(0)
                        clearInputs(
                            stallNameInput,
                            foodNameInput,
                            priceInput,
                            ratingInput,
                            noteInput,
                        )
                    } else {
                        Toast.makeText(
                            requireContext(),
                            response.errorBody()?.string() ?: "Could not save food",
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                } catch (error: Exception) {
                    Toast.makeText(
                        requireContext(),
                        error.message ?: "Network error",
                        Toast.LENGTH_LONG,
                    ).show()
                } finally {
                    submitButton.isEnabled = true
                }
            }
        }
    }

    private suspend fun resolveStallId(token: String, stallName: String): String {
        val stallsResponse = ApiClient.instance.getAllStalls(token)

        if (!stallsResponse.isSuccessful) {
            throw IllegalStateException("Could not load stalls")
        }

        val existingStall = stallsResponse.body()
            ?.stalls
            ?.firstOrNull { it.name.equals(stallName, ignoreCase = true) }

        if (existingStall != null) {
            return existingStall.id
        }

        val createResponse = ApiClient.instance.createStall(
            token = token,
            request = StallRequest(name = stallName),
        )

        if (!createResponse.isSuccessful) {
            throw IllegalStateException("Could not create stall")
        }

        return createResponse.body()?.stall?.id
            ?: throw IllegalStateException("Created stall did not have an ID")
    }

    private fun clearInputs(vararg inputs: EditText) {
        inputs.forEach { it.text.clear() }
    }
}