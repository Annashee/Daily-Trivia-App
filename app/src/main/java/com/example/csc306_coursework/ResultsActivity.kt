package com.example.csc306_coursework

import android.os.Bundle
import android.content.Intent
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class ResultsActivity : AppCompatActivity() {

    private lateinit var timesUpTextView: TextView
    private lateinit var timeTakenTextView: TextView
    private lateinit var difficultyTextView: TextView
    private lateinit var scoreTextView: TextView
    private lateinit var categoryTextView: TextView
    private lateinit var questionTypeTextView: TextView
    private lateinit var correctAnswersTextView: TextView
    private lateinit var doneButton: Button

    private val db = FirebaseFirestore.getInstance()
    private val mAuth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_results)

        // Initialize views
        timesUpTextView = findViewById(R.id.times_up_text)
        timeTakenTextView = findViewById(R.id.time_taken_text)
        difficultyTextView = findViewById(R.id.difficulty_text)
        scoreTextView = findViewById(R.id.score_text)
        categoryTextView = findViewById(R.id.category_text)
        questionTypeTextView = findViewById(R.id.question_type_text)
        correctAnswersTextView = findViewById(R.id.correct_answers_text)
        doneButton = findViewById(R.id.done_button)

        // Retrieve data from Intent
        val timeTaken = intent.getLongExtra("TIME_TAKEN", 0L)
        val difficulty = intent.getStringExtra("DIFFICULTY") ?: "Unknown"
        val score = intent.getIntExtra("SCORE", 0)
        val categoryName = intent.getStringExtra("CATEGORY_NAME") ?: "Unknown"  // Retrieve category name
        val questionType = intent.getStringExtra("QUESTION_TYPE") ?: "Multiple Choice"
        val correctAnswers = intent.getIntExtra("CORRECT_ANSWERS", 0)
        val numQuestions = intent.getIntExtra("NUM_QUESTIONS", 10)

        // Set text views with the results data
        timesUpTextView.text = "Time's up!"
        timeTakenTextView.text = "Time Taken: ${timeTaken}s"
        difficultyTextView.text = "Difficulty: $difficulty"
        scoreTextView.text = "Score: $score"
        categoryTextView.text = "Category: $categoryName"  // Display the category name here
        questionTypeTextView.text = "Question Type: $questionType"
        correctAnswersTextView.text = "Correct: $correctAnswers/$numQuestions"

        // Save quiz result to Firestore
        saveQuizResultToFirestore(
            category = categoryName,
            timeTaken = timeTaken,
            numQuestions = numQuestions,
            difficulty = difficulty,
            quizType = questionType,
            score = score
        )

        // Done button functionality
        doneButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun saveQuizResultToFirestore(
        category: String,
        timeTaken: Long,
        numQuestions: Int,
        difficulty: String,
        quizType: String,
        score: Int
    ) {
        val currentUser = mAuth.currentUser
        currentUser?.let {
            val userId = it.uid

            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val currentDateTime = dateFormat.format(Date())

            val quizResult = QuizResult(
                category = category,
                timeTaken = "$timeTaken seconds",
                numQuestions = numQuestions,
                difficulty = difficulty,
                quizType = quizType,
                score = score,
                dateTime = currentDateTime
            )

            db.collection("users").document(userId).collection("past_quizzes")
                .add(quizResult)
                .addOnSuccessListener {
                    println("Quiz result saved successfully with date and time.")
                }
                .addOnFailureListener { exception ->
                    println("Failed to save quiz result: ${exception.message}")
                }

            val userRef = db.collection("users").document(userId)
            userRef.get().addOnSuccessListener { document ->
                if (document.exists()) {
                    val currentTotalScore = document.getLong("totalScore")?.toInt() ?: 0
                    val newTotalScore = currentTotalScore + score

                    userRef.update("totalScore", newTotalScore)
                        .addOnSuccessListener {
                            println("Total score updated successfully.")
                        }
                        .addOnFailureListener { e ->
                            println("Failed to update total score: ${e.message}")
                        }
                }
            }
        }
    }
}


