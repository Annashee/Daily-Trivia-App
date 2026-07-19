package com.example.csc306_coursework

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class PastQuizzesActivity : AppCompatActivity() {

    private lateinit var pastQuizzesRecyclerView: RecyclerView
    private lateinit var firestore: FirebaseFirestore
    private lateinit var backButton: Button
    private var listenerRegistration: ListenerRegistration? = null // For real-time updates

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_past_quizzes)

        // Initialize views
        pastQuizzesRecyclerView = findViewById(R.id.past_quizzes_recycler_view)
        backButton = findViewById(R.id.back_button)

        // Setup RecyclerView layout manager
        pastQuizzesRecyclerView.layoutManager = LinearLayoutManager(this)

        // Initialize Firestore
        firestore = FirebaseFirestore.getInstance()

        // Fetch past quizzes from Firestore
        fetchPastQuizzes()

        // Back button to navigate to main activity
        backButton.setOnClickListener {
            navigateBackToMainActivity()
        }
    }

    private fun fetchPastQuizzes() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show()
            return
        }

        // Real-time snapshot listener for user-specific past quizzes
        listenerRegistration = firestore.collection("users")
            .document(currentUser.uid)
            .collection("past_quizzes")
            .addSnapshotListener { result, exception ->
                if (exception != null) {
                    Toast.makeText(this, "Error fetching past quizzes: ${exception.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                // Map Firestore documents to QuizResult objects
                val pastQuizzes = result?.documents?.mapNotNull { document ->
                    document.toObject(QuizResult::class.java)
                } ?: emptyList()

                // Update RecyclerView adapter
                if (pastQuizzes.isNotEmpty()) {
                    val adapter = PastQuizzesAdapter(pastQuizzes)
                    pastQuizzesRecyclerView.adapter = adapter
                } else {
                    Toast.makeText(this, "No past quizzes found.", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // Method to save a quiz result to Firestore
    fun saveQuizResult(quizResult: QuizResult) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show()
            return
        }

        firestore.collection("users")
            .document(currentUser.uid)
            .collection("past_quizzes")
            .add(quizResult)
            .addOnSuccessListener {
                Toast.makeText(this, "Quiz result saved successfully.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error saving quiz result: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun navigateBackToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Remove Firestore listener when activity is destroyed
        listenerRegistration?.remove()
    }
}
