package com.example.bitelog.ui.add

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.example.bitelog.R
import com.example.bitelog.api.ApiClient
import com.example.bitelog.data.requests.FoodRequest
import com.example.bitelog.data.requests.StallRequest
import com.example.bitelog.helper.TokenManager
import kotlinx.coroutines.launch

class QuickAddFragment : Fragment() {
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
        val imageUrlInput = view.findViewById<EditText>(R.id.quickAddImageUrl)
        val submitButton = view.findViewById<Button>(R.id.quickAddSubmit)

        submitButton.setOnClickListener {
            val stallName = stallNameInput.text.toString().trim()
            val foodName = foodNameInput.text.toString().trim()
            val priceText = priceInput.text.toString().trim()
            val ratingText = ratingInput.text.toString().trim()
            val note = noteInput.text.toString().trim().ifEmpty { null }
            val imageUrl = imageUrlInput.text.toString().trim().ifEmpty { null }

            if (stallName.isEmpty()) {
                stallNameInput.error = "Stall name is required"
                return@setOnClickListener
            }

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

            val token = TokenManager(requireContext()).getToken()
            if (token == null) {
                Toast.makeText(requireContext(), "Please log in first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            submitButton.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val stallId = resolveStallId("Bearer $token", stallName)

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
                        clearInputs(
                            stallNameInput,
                            foodNameInput,
                            priceInput,
                            ratingInput,
                            noteInput,
                            imageUrlInput,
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