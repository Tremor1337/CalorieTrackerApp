package com.example.calorietrackerapp

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.*
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.calorietrackerapp.data.FoodEntry
import com.example.calorietrackerapp.viewmodel.HistoryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryFragment : Fragment() {

    private lateinit var historyViewModel: HistoryViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_history, container, false)

        // Initialize ViewModel
        historyViewModel = ViewModelProvider(this).get(HistoryViewModel::class.java)

        recyclerView = view.findViewById(R.id.historyRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        historyAdapter = HistoryAdapter(emptyList(), requireContext()) { foodEntry ->
            showEditDeleteDialog(foodEntry)
        }
        recyclerView.adapter = historyAdapter

        // Observe food entries LiveData from the ViewModel
        historyViewModel.foodEntries.observe(viewLifecycleOwner) { foodEntries ->
            historyAdapter.updateData(foodEntries)
        }

        return view
    }

    private fun showEditDeleteDialog(foodEntry: FoodEntry) {
        val options = arrayOf("Edit", "Delete")

        AlertDialog.Builder(requireContext())
            .setTitle("Choose an action")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showEditDialog(foodEntry) // Edit option
                    1 -> deleteFoodEntry(foodEntry.id) // Delete option
                }
            }
            .show()
    }

    private fun showEditDialog(foodEntry: FoodEntry) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_food, null)
        val foodNameInput = dialogView.findViewById<EditText>(R.id.editFoodName)
        val caloriesInput = dialogView.findViewById<EditText>(R.id.editCalories)

        // Pre-fill existing values
        foodNameInput.setText(foodEntry.foodName)
        caloriesInput.setText(foodEntry.calories.toString())

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Food Entry")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newName = foodNameInput.text.toString().trim()
                val newCalories = caloriesInput.text.toString().trim().toDoubleOrNull() ?: foodEntry.calories

                if (newName.isNotEmpty()) {
                    val updatedEntry = foodEntry.copy(foodName = newName, calories = newCalories)
                    historyViewModel.updateFoodEntry(updatedEntry)
                } else {
                    Toast.makeText(requireContext(), "Food name cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteFoodEntry(foodId: Int) {
        historyViewModel.deleteFoodEntry(foodId)
    }

    class HistoryAdapter(
        private var foodList: List<FoodEntry>,
        private val context: Context,
        private val onItemLongClick: (FoodEntry) -> Unit
    ) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

        class HistoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val foodNameTextView: TextView = view.findViewById(R.id.foodNameTextView)
            val calorieTextView: TextView = view.findViewById(R.id.calorieTextView)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_food_entry, parent, false)
            return HistoryViewHolder(view)
        }

        override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
            val foodEntry = foodList[position]
            holder.foodNameTextView.text = foodEntry.foodName
            holder.calorieTextView.text = "${foodEntry.calories} kcal per ${foodEntry.servingSize} ${foodEntry.servingUnit}"

            // Long press to show Edit/Delete options
            holder.itemView.setOnLongClickListener {
                onItemLongClick(foodEntry)
                true
            }
        }

        override fun getItemCount(): Int = foodList.size

        fun updateData(newFoodList: List<FoodEntry>) {
            foodList = newFoodList
            notifyDataSetChanged()
        }
    }
}
