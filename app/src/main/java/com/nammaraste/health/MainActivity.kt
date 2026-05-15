package com.nammaraste.health

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.nammaraste.health.data.local.NammaRasteDatabase
import com.nammaraste.health.data.repository.RoadRepository
import com.nammaraste.health.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    // Database and repository accessible to all fragments via activity
    val database by lazy { NammaRasteDatabase.getDatabase(this) }
    val repository by lazy { RoadRepository(database) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Wire up Navigation Component
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        navController = navHostFragment.navController

        // Connect bottom nav to nav controller
        binding.bottomNavigationView.setupWithNavController(navController)

        // Update toolbar title as user navigates
        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.tvToolbarTitle.text = when (destination.id) {
                R.id.dashboardFragment  -> "Namma-Raste Health"
                R.id.roadsFragment      -> "Road Directory"
                R.id.reportFragment     -> "Report Damage"
                R.id.rankingsFragment   -> "Rankings"
                R.id.mapFragment        -> "Damage Map"
                R.id.addRoadFragment    -> "Add New Road"
                R.id.roadDetailFragment -> "Road Detail"
                else -> "Namma-Raste Health"
            }
        }
    }

    // Handle back button for fragments
    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}