package com.example.calorietrackerapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.calorietrackerapp.data.DatabaseHelper
import com.example.calorietrackerapp.data.FoodEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val databaseHelper = DatabaseHelper(application)

    private val _foodEntries = MutableLiveData<List<FoodEntry>>()
    val foodEntries: LiveData<List<FoodEntry>> get() = _foodEntries

    init {
        loadHistory()
    }

    private fun loadHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            val foodEntriesList = databaseHelper.getAllFoodEntries()
            withContext(Dispatchers.Main) {
                _foodEntries.value = foodEntriesList
            }
        }
    }

    fun updateFoodEntry(foodEntry: FoodEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            databaseHelper.updateFoodEntry(foodEntry)
            loadHistory() // Reload updated history
        }
    }

    fun deleteFoodEntry(foodId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            databaseHelper.deleteFoodEntry(foodId)
            loadHistory() // Reload updated history
        }
    }
}
