package com.example.csc306_coursework

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class LeaderboardActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: LeaderboardAdapter
    private lateinit var backButton: Button
    private val db = FirebaseFirestore.getInstance() // Initialize Firestore instance

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)

        // Initialize views
        recyclerView = findViewById(R.id.leaderboard_recycler_view)
        backButton = findViewById(R.id.back_button)

        // Set up RecyclerView with LinearLayoutManager
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Initialize the adapter with empty data (we'll update it once data is fetched)
        adapter = LeaderboardAdapter(emptyList())
        recyclerView.adapter = adapter

        // Back button click listener to go back to previous screen
        backButton.setOnClickListener {
            finish()
        }

        // Fetch leaderboard data from Firestore
        fetchLeaderboardData()
    }

    // Function to fetch leaderboard data from Firestore
    private fun fetchLeaderboardData() {
        db.collection("users") // Query the 'users' collection
            .orderBy("totalScore", Query.Direction.DESCENDING) // Sort by totalScore in descending order
            .get()
            .addOnSuccessListener { documents ->
                val leaderboardEntries = mutableListOf<LeaderboardEntry>()
                var rank = 1

                for (document in documents) {
                    val username = document.getString("username") ?: "Unknown"
                    val totalScore = document.getLong("totalScore")?.toInt() ?: 0

                    // Create leaderboard entry with dynamic rank
                    leaderboardEntries.add(LeaderboardEntry(rank, username, totalScore))
                    rank++
                }

                // Update the adapter with the fetched and sorted leaderboard data
                adapter.updateLeaderboard(leaderboardEntries)
            }
            .addOnFailureListener { exception ->
                // Handle any errors
                exception.printStackTrace()
            }
    }
}
