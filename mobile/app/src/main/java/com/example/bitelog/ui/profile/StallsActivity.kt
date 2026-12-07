package com.example.bitelog.ui.profile

import android.text.InputType
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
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
import com.example.bitelog.data.models.Stall
import com.example.bitelog.data.requests.StallRequest
import com.example.bitelog.helper.TokenManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class StallsActivity : AppCompatActivity() {
    private lateinit var list: RecyclerView
    private lateinit var status: TextView
    private lateinit var retry: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_stalls)

        val root = findViewById<View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.managementBack).setOnClickListener { finish() }
        list = findViewById(R.id.managementList)
        status = findViewById(R.id.managementStatus)
        retry = findViewById(R.id.managementRetry)
        list.layoutManager = LinearLayoutManager(this)
        retry.setOnClickListener { loadStalls() }
        loadStalls()
    }

    private fun loadStalls() {
        val token = TokenManager(this).getToken()
        if (token == null) {
            status.text = "Sign in to manage your stalls."
            status.visibility = View.VISIBLE
            retry.visibility = View.GONE
            return
        }

        status.text = "Loading stalls..."
        status.visibility = View.VISIBLE
        retry.visibility = View.GONE
        list.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = ApiClient.instance.getAllStalls("Bearer $token")
                if (!response.isSuccessful) throw IllegalStateException("Could not load stalls")
                val stalls = response.body()?.stalls.orEmpty()
                if (stalls.isEmpty()) {
                    status.text = "No stalls saved yet."
                    status.visibility = View.VISIBLE
                    return@launch
                }

                list.adapter = StallAdapter(stalls, ::showEditDialog, ::confirmDelete)
                status.visibility = View.GONE
                list.visibility = View.VISIBLE
            } catch (error: Exception) {
                status.text = error.message ?: "Network error"
                retry.visibility = View.VISIBLE
            }
        }
    }

    private fun confirmDelete(stall: Stall) {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Delete stall?")
            .setMessage("Delete ${stall.name}? Foods saved under this stall may be affected.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete", null)
            .create()
        dialog.setOnShowListener {
            val deleteButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            deleteButton.setOnClickListener {
                val token = TokenManager(this).getToken()
                if (token == null) {
                    Toast.makeText(this, "Sign in to delete this stall", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                deleteButton.isEnabled = false
                lifecycleScope.launch {
                    try {
                        val response = ApiClient.instance.deleteStall("Bearer $token", stall.id)
                        if (!response.isSuccessful) throw IllegalStateException("Could not delete stall")
                        dialog.dismiss()
                        Toast.makeText(this@StallsActivity, "Stall deleted", Toast.LENGTH_SHORT).show()
                        loadStalls()
                    } catch (error: Exception) {
                        Toast.makeText(this@StallsActivity, error.message ?: "Could not delete stall", Toast.LENGTH_LONG).show()
                    } finally {
                        if (dialog.isShowing) deleteButton.isEnabled = true
                    }
                }
            }
        }
        dialog.show()
    }

    private fun showEditDialog(stall: Stall) {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), 0)
        }
        val nameInput = addField(content, "Stall name", stall.name, InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)
        val stallNoteInput = addField(
            content,
            "Stall notes (optional)",
            stall.stallNote.orEmpty(),
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE,
        ).apply {
            minLines = 2
            gravity = android.view.Gravity.TOP
        }
        val locationNoteInput = addField(
            content,
            "Location notes (optional)",
            stall.locationNote.orEmpty(),
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE,
        ).apply {
            minLines = 2
            gravity = android.view.Gravity.TOP
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit stall")
            .setView(content)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = nameInput.text.toString().trim()
                if (name.isEmpty()) {
                    nameInput.error = "Stall name is required"
                    return@setOnClickListener
                }

                val token = TokenManager(this).getToken()
                if (token == null) {
                    Toast.makeText(this, "Sign in to update this stall", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                saveButton.isEnabled = false
                lifecycleScope.launch {
                    try {
                        val response = ApiClient.instance.updateStall(
                            token = "Bearer $token",
                            id = stall.id,
                            request = StallRequest(
                                name = name,
                                stallNote = stallNoteInput.text.toString().trim().ifEmpty { null },
                                locationNote = locationNoteInput.text.toString().trim().ifEmpty { null },
                                latitude = stall.latitude,
                                longitude = stall.longitude,
                                imageUrl = stall.imageUrl,
                            ),
                        )
                        if (!response.isSuccessful) throw IllegalStateException("Could not update stall")
                        dialog.dismiss()
                        loadStalls()
                    } catch (error: Exception) {
                        Toast.makeText(this@StallsActivity, error.message ?: "Could not update stall", Toast.LENGTH_LONG).show()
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

    private class StallAdapter(
        private val stalls: List<Stall>,
        private val onEdit: (Stall) -> Unit,
        private val onDelete: (Stall) -> Unit,
    ) : RecyclerView.Adapter<StallAdapter.StallViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StallViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_management, parent, false)
            return StallViewHolder(view)
        }

        override fun onBindViewHolder(holder: StallViewHolder, position: Int) {
            val stall = stalls[position]
            holder.title.text = stall.name
            holder.subtitle.text = stall.locationNote?.takeIf { it.isNotBlank() } ?: "No location notes"
            holder.detail.text = stall.stallNote?.takeIf { it.isNotBlank() } ?: "No stall notes"
            holder.edit.setOnClickListener { onEdit(stall) }
            holder.delete.setOnClickListener { onDelete(stall) }
        }

        override fun getItemCount(): Int = stalls.size

        private class StallViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val title: TextView = view.findViewById(R.id.managementItemTitle)
            val subtitle: TextView = view.findViewById(R.id.managementItemSubtitle)
            val detail: TextView = view.findViewById(R.id.managementItemDetail)
            val edit: Button = view.findViewById(R.id.managementEdit)
            val delete: Button = view.findViewById(R.id.managementDelete)
        }
    }
}