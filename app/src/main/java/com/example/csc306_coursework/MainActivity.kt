package com.example.csc306_coursework

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var mAuth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize FirebaseAuth
        mAuth = FirebaseAuth.getInstance()

        // Set up the notification channel
        setupNotificationChannel()

        // Initialize the Drawer Layout and Toolbar
        drawerLayout = findViewById(R.id.drawer_layout)
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Set up NavigationView
        val navigationView = findViewById<NavigationView>(R.id.nav_view)
        navigationView.setNavigationItemSelectedListener(this)

        // Action bar toggle for navigation drawer
        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar, R.string.open_nav, R.string.close_nav
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Load the HomeFragment by default
        if (savedInstanceState == null) {
            loadFragment(HomeFragment(), R.id.nav_home)
        }
    }

    /**
     * Sets up the notification channel for API 26+.
     */
    private fun setupNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Trivia Notifications"
            val descriptionText = "Daily trivia reminders"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("TriviaAppChannel", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Helper function to load fragments.
     */
    private fun loadFragment(fragment: androidx.fragment.app.Fragment, navItemId: Int) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment, fragment::class.java.simpleName)
            .commit()

        val navigationView = findViewById<NavigationView>(R.id.nav_view)
        navigationView.setCheckedItem(navItemId)
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> loadFragment(HomeFragment(), R.id.nav_home)
            R.id.nav_settings -> loadFragment(SettingsFragment(), R.id.nav_settings)
            R.id.nav_share -> loadFragment(ShareFragment(), R.id.nav_share)
            R.id.nav_account -> loadFragment(AccountFragment(), R.id.nav_account)
            R.id.nav_logout -> logout()
        }

        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    /**
     * Handles user logout.
     */
    private fun logout() {
        mAuth.signOut()
        Toast.makeText(this, "Logged out!", Toast.LENGTH_SHORT).show()

        // Navigate to LoginActivity
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish() // Close MainActivity after logging out
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}
