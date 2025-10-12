package com.progresser.workoutprogresstracker

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var navBar: BottomNavigationView
    private val wodTab = WodFragment()
    private val plannerTab = PlannerFragment()
    private val settingsTab = SettingsFragment()
    private var activeTab: Fragment = wodTab

    private fun loadTheme() {
        val prefs = getSharedPreferences("WptTheme", MODE_PRIVATE)
        val mode = prefs.getInt("whatTheme", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    private fun changeTab(selectedTab: Fragment){
        if(selectedTab == activeTab){
            return
        }
        else{
            supportFragmentManager.beginTransaction().hide(activeTab).show(selectedTab).commit()
            activeTab = selectedTab
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        loadTheme()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        navBar = findViewById(R.id.navigationBar)

        supportFragmentManager.beginTransaction().add(R.id.mainContainer, wodTab).add(R.id.mainContainer, plannerTab).hide(plannerTab).add(R.id.mainContainer, settingsTab).hide(settingsTab).commit()
        navBar.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_wod -> {
                    changeTab(wodTab)
                    true
                }
                R.id.nav_settings -> {
                    changeTab(settingsTab)
                    true
                }
                R.id.nav_planner -> {
                    changeTab(plannerTab)
                    true
                }
                else -> {
                    false
                }
            }
        }

        navBar.selectedItemId = R.id.nav_wod

    }
}