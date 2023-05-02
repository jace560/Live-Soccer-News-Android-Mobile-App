package com.upei.stockmarket

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.navigation.findNavController
import androidx.navigation.ui.NavigationUI
import com.upei.stockmarket.databinding.ActivityHomeBinding

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val binding = ActivityHomeBinding.inflate(layoutInflater)

        val greeting = resources.getString((R.string.welcome))
        val name = intent.getStringExtra("name")
        title = "$greeting $name"

        setContentView(binding.root)

        binding.homeBottomNavigationView.setOnItemSelectedListener {

            val navController = findNavController(R.id.home_nav_host_fragment)
            NavigationUI.onNavDestinationSelected(it, navController)
            true
        }

        val activity = this
        val menuHost: MenuHost = this
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.logout_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.logout_menuItem -> {
                        val intent = Intent(activity, MainActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(intent)
                        true
                    }

                    else -> false
                }
            }

        })

    }
}