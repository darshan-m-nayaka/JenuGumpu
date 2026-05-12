package com.jenugumpu.app.presentation.main

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.google.android.material.snackbar.Snackbar
import com.jenugumpu.app.R
import com.jenugumpu.app.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private var isBottomNavUpdating = false
    private val menuDestinations = setOf(
        R.id.homeFragment,
        R.id.harvestFragment,
        R.id.gradingFragment,
        R.id.stockFragment,
        R.id.moreFragment
    )
    private val quickActionDestinations = setOf(
        R.id.priceFragment,
        R.id.batchFragment,
        R.id.profitFragment
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNavigation()
        observeConnectivity()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            if (isBottomNavUpdating) return@setOnItemSelectedListener true
            val destinationId = item.itemId
            if (navController.currentDestination?.id == destinationId) {
                return@setOnItemSelectedListener true
            }
            val options = navOptions {
                launchSingleTop = true
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
            }
            runCatching {
                navController.navigate(destinationId, null, options)
            }.isSuccess
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when {
                destination.id in menuDestinations -> {
                    binding.bottomNavigation.isVisible = true
                    isBottomNavUpdating = true
                    binding.bottomNavigation.selectedItemId = destination.id
                    isBottomNavUpdating = false
                }
                destination.id in quickActionDestinations -> {
                    binding.bottomNavigation.isVisible = true
                }
                else -> {
                    binding.bottomNavigation.isVisible = false
                }
            }
        }
    }

    private fun observeConnectivity() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val isOnline = cm.getNetworkCapabilities(cm.activeNetwork)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

        if (!isOnline) {
            showOfflineBanner()
        }
    }

    private fun showOfflineBanner() {
        binding.offlineBanner.isVisible = true
    }

    fun hideOfflineBanner() {
        binding.offlineBanner.isVisible = false
    }

    fun showSnackbar(message: String, actionText: String? = null, action: (() -> Unit)? = null) {
        val snackbar = Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
        if (actionText != null && action != null) {
            snackbar.setAction(actionText) { action() }
        }
        snackbar.show()
    }
}
