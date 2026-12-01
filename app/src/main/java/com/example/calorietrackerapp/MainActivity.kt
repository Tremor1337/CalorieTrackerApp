package com.example.calorietrackerapp

import android.content.SharedPreferences
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.calorietrackerapp.viewmodel.ThemeViewModel
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var drawerToggle: ActionBarDrawerToggle
    private lateinit var themeViewModel: ThemeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize ViewModel for Theme Persistence
        themeViewModel = ViewModelProvider(this).get(ThemeViewModel::class.java)

        // Initialize DrawerLayout and NavigationView
        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.nav_view)

        // Set up Drawer Toggle
        drawerToggle = ActionBarDrawerToggle(
            this, drawerLayout, R.string.nav_open, R.string.nav_close
        )
        drawerLayout.addDrawerListener(drawerToggle)
        drawerToggle.syncState()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeButtonEnabled(true)

        // Load stored theme mode from SharedPreferences and pass it to ViewModel
        sharedPreferences = getSharedPreferences("AppSettings", MODE_PRIVATE)
        val isNightMode = sharedPreferences.getBoolean("NightMode", false)
        themeViewModel.restoreTheme(isNightMode)
        setNightMode(isNightMode)

        // Observe Theme Changes
        themeViewModel.isNightMode.observe(this) { isNight ->
            AppCompatDelegate.setDefaultNightMode(
                if (isNight) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        // Handle Navigation Menu Item Clicks
        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_scan_food -> loadFragment(ScanFoodFragment())
                R.id.nav_history -> loadFragment(HistoryFragment())
                R.id.nav_toggle_theme -> toggleTheme()
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        // Load default fragment if needed
        if (savedInstanceState == null) {
            loadFragment(ScanFoodFragment())
        }
    }

    // Handle Drawer Toggle Clicks
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (drawerToggle.onOptionsItemSelected(item)) {
            true
        } else {
            super.onOptionsItemSelected(item)
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    // Toggle Night Mode without resetting the app
    private fun toggleTheme() {
        val isNightMode = sharedPreferences.getBoolean("NightMode", false)
        val editor = sharedPreferences.edit()
        editor.putBoolean("NightMode", !isNightMode)
        editor.apply()

        // Update ViewModel to notify observers
        themeViewModel.setNightMode(!isNightMode)
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }

    private fun setNightMode(isNight: Boolean) {
        AppCompatDelegate.setDefaultNightMode(
            if (isNight) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        // ✅ Ensure UI updates immediately without full activity recreation
        window.decorView.setBackgroundColor(
            ContextCompat.getColor(this, if (isNight) R.color.background_dark else R.color.background_light)
        )
    }
}
