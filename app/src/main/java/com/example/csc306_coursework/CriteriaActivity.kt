package com.example.csc306_coursework

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONException

class CriteriaActivity : AppCompatActivity() {

    private lateinit var difficultySpinner: Spinner
    private lateinit var questionTypeSpinner: Spinner
    private lateinit var numberOfQuestionsSpinner: Spinner
    private lateinit var timerSpinner: Spinner
    private lateinit var startQuizButton: Button

    private var selectedCategoryId: Int = 9
    private var selectedDifficulty: String = "easy"
    private var selectedQuestionType: String = "multiple"
    private var selectedNumberOfQuestions: Int = 10
    private var selectedTimer: Long = 60000 // Default to 1 minute

    private val difficulties = mutableListOf<String>()
    private val questionTypes = mutableListOf<String>()
    private val questionNumbers = (1..50).toList()
    private val timerOptions = listOf("10 seconds", "30 seconds", "1 minute", "2 minutes", "3 minutes", "No Timer")

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_criteria)

        // toolbar as the app bar
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        // back button in the toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        difficultySpinner = findViewById(R.id.difficulty_spinner)
        questionTypeSpinner = findViewById(R.id.question_type_spinner)
        numberOfQuestionsSpinner = findViewById(R.id.question_number_spinner)
        timerSpinner = findViewById(R.id.timer_spinner)
        startQuizButton = findViewById(R.id.start_button)

        val categoryName = intent.getStringExtra("CATEGORY_NAME")
        selectedCategoryId = intent.getIntExtra("CATEGORY_ID", 9)

        // Pass the category name to the category_title TextView
        findViewById<TextView>(R.id.category_title).text = categoryName

        fetchCriteriaFromApi()

        // Populate the number of questions spinner
        val numberAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, questionNumbers)
        numberOfQuestionsSpinner.adapter = numberAdapter

        // Populate the timer spinner
        val timerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, timerOptions)
        timerSpinner.adapter = timerAdapter

        // Set the listeners for the start button after fetching the criteria
        startQuizButton.setOnClickListener {
            selectedDifficulty = difficultySpinner.selectedItem.toString().lowercase()
            selectedQuestionType = if (questionTypeSpinner.selectedItem.toString() == "Multiple Choice") {
                "multiple"
            } else {
                "boolean"
            }
            selectedNumberOfQuestions = numberOfQuestionsSpinner.selectedItem.toString().toInt()
            selectedTimer = when (timerSpinner.selectedItem.toString()) {
                "10 seconds" -> 10000
                "30 seconds" -> 30000
                "1 minute" -> 60000
                "2 minutes" -> 120000
                "3 minutes" -> 180000
                else -> 0 // No Timer
            }

            // Pass the data to QuizActivity
            val intent = Intent(this, QuizActivity::class.java)
            intent.putExtra("CATEGORY_ID", selectedCategoryId)
            intent.putExtra("CATEGORY_NAME", categoryName)
            intent.putExtra("DIFFICULTY", selectedDifficulty)
            intent.putExtra("QUESTION_TYPE", selectedQuestionType)
            intent.putExtra("NUMBER_OF_QUESTIONS", selectedNumberOfQuestions)
            intent.putExtra("TIMER_DURATION", selectedTimer)
            startActivity(intent)
        }
    }

    // Handle back button in the toolbar to navigate only to CategoryActivity
    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                // Navigate back to CategoryActivity only
                val intent = Intent(this, CategoryActivity::class.java)  // Ensuring it always goes to CategoryActivity
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // Fetch difficulty and question type options dynamically from the API
    private fun fetchCriteriaFromApi() {
        val url = "https://opentdb.com/api_category.php"

        val queue = Volley.newRequestQueue(this)

        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.GET, url, null,
            Response.Listener { response ->
                try {
                    // Add predefined difficulty levels and question types
                    difficulties.addAll(listOf("Easy", "Medium", "Hard"))
                    questionTypes.addAll(listOf("Multiple Choice", "True/False"))

                    // Set up the spinner for difficulties
                    val difficultyAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, difficulties)
                    difficultySpinner.adapter = difficultyAdapter

                    // Set up the spinner for question types
                    val questionTypeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, questionTypes)
                    questionTypeSpinner.adapter = questionTypeAdapter

                } catch (e: JSONException) {
                    Toast.makeText(this, "Error parsing criteria", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Toast.makeText(this, "Error fetching criteria", Toast.LENGTH_SHORT).show()
            })

        queue.add(jsonObjectRequest)
    }
}
