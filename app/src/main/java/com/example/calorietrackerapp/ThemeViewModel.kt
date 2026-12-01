package com.example.calorietrackerapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ThemeViewModel : ViewModel() {

    // LiveData to hold the theme mode (true for night mode, false for light mode)
    private val _isNightMode = MutableLiveData<Boolean>()
    val isNightMode: LiveData<Boolean> get() = _isNightMode

    // Set the current theme mode
    fun setNightMode(isNight: Boolean) {
        _isNightMode.value = isNight
    }

    // Restore the theme mode from SharedPreferences
    fun restoreTheme(isNight: Boolean) {
        _isNightMode.value = isNight
    }
}
