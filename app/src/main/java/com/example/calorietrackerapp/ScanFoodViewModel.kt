package com.example.calorietrackerapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ScanFoodViewModel : ViewModel() {

    // LiveData to store the food details, such as name and calorie info
    private val _foodName = MutableLiveData<String>()
    val foodName: LiveData<String> get() = _foodName

    private val _calories = MutableLiveData<String>()
    val calories: LiveData<String> get() = _calories

    private val _foodImageUri = MutableLiveData<String>()
    val foodImageUri: LiveData<String> get() = _foodImageUri

    // Method to set food information
    fun setFoodDetails(name: String, calorieInfo: String, imageUri: String) {
        _foodName.value = name
        _calories.value = calorieInfo
        _foodImageUri.value = imageUri
    }

    // Method to clear food information
    fun clearFoodDetails() {
        _foodName.value = ""
        _calories.value = ""
        _foodImageUri.value = ""
    }
}
