package com.example.csc306_coursework

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

class QuizActivity : AppCompatActivity() {

    private var categoryId: Int = 9
    private var categoryName: String = "General Knowledge"
    private var difficulty: String = "easy"
    private var questionType: String = "multiple"
    private var numberOfQuestions: Int = 10
    private var timerDuration: Long = 60000
    private var correctAnswersCount: Int = 0

    private var currentQuestionIndex: Int = 0
    private var score: Int = 0
    private lateinit var questions: JSONArray
    private lateinit var questionTextView: TextView
    private lateinit var optionsContainer: LinearLayout
    private lateinit var questionProgress: TextView
    private lateinit var scoreText: TextView
    private lateinit var timerText: TextView
    private lateinit var finishButton: Button
    private lateinit var progressBar: ProgressBar

    private var quizTimer: CountDownTimer? = null
    private var timeLeft: Long = timerDuration
    private var startTime: Long = 0

    // Define points per correct answer based on difficulty
    private val pointsPerCorrectAnswer = mapOf(
        "easy" to 10,
        "medium" to 20,
        "hard" to 30
    )

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz2)

        // Retrieve data from Intent
        categoryId = intent.getIntExtra("CATEGORY_ID", 9)
        categoryName = intent.getStringExtra("CATEGORY_NAME") ?: "General Knowledge"
        difficulty = intent.getStringExtra("DIFFICULTY") ?: "easy"
        questionType = intent.getStringExtra("QUESTION_TYPE") ?: "multiple"
        numberOfQuestions = intent.getIntExtra("NUMBER_OF_QUESTIONS", 10)
        timerDuration = intent.getLongExtra("TIMER_DURATION", 60000)

        // Initialize views
        questionTextView = findViewById(R.id.question_text)
        optionsContainer = findViewById(R.id.options_container)
        questionProgress = findViewById(R.id.question_progress)
        scoreText = findViewById(R.id.score_text)
        timerText = findViewById(R.id.timer_display)
        finishButton = findViewById(R.id.finish_button)
        progressBar = findViewById(R.id.progress_bar)

        // Configure ProgressBar
        progressBar.max = numberOfQuestions
        progressBar.progress = 0

        finishButton.visibility = Button.GONE // Initially hide finish button

        fetchQuestions()
        finishButton.setOnClickListener { navigateToResults() }
        startQuizTimer()
    }

    private fun fetchQuestions() {
        val url = "https://opentdb.com/api.php?amount=$numberOfQuestions&category=$categoryId&difficulty=$difficulty&type=$questionType"
        val queue = Volley.newRequestQueue(this)

        val jsonObjectRequest = JsonObjectRequest(Request.Method.GET, url, null,
            { response ->
                val results = response.optJSONArray("results")
                if (results == null || results.length() == 0) {
                    Toast.makeText(this, "No questions available for this selection.", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    questions = results
                    displayQuestion()
                }
            },
            {
                Toast.makeText(this, "Error fetching questions.", Toast.LENGTH_SHORT).show()
            }
        )
        queue.add(jsonObjectRequest)
    }

    private fun displayQuestion() {
        val question = questions.optJSONObject(currentQuestionIndex) ?: return

        val questionText = question.optString("question")
        val correctAnswer = question.optString("correct_answer")
        val incorrectAnswers = question.optJSONArray("incorrect_answers")


        questionTextView.text = questionText
        questionProgress.text = "Question: ${currentQuestionIndex + 1}/$numberOfQuestions"
        scoreText.text = "Score: $score"
        progressBar.progress = currentQuestionIndex + 1


        optionsContainer.removeAllViews()
        val allAnswers = mutableListOf(correctAnswer).apply {
            if (questionType == "multiple") {
                for (i in 0 until incorrectAnswers.length()) {
                    add(incorrectAnswers.optString(i))
                }
            } else {
                add("True")
                add("False")
            }
        }.shuffled()

        for (answer in allAnswers) {
            val button = Button(this).apply {
                text = answer
                setOnClickListener { checkAnswer(this, correctAnswer) }
            }
            optionsContainer.addView(button)
        }
    }

    private fun startQuizTimer() {
        startTime = System.currentTimeMillis()

        quizTimer = object : CountDownTimer(timerDuration, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeft = millisUntilFinished
                timerText.text = "Time Left: ${millisUntilFinished / 1000}s"
            }

            override fun onFinish() {
                Toast.makeText(this@QuizActivity, "Time's up!", Toast.LENGTH_SHORT).show()
                navigateToResults()
            }
        }.start()
    }

    private fun checkAnswer(selectedButton: Button, correctAnswer: String) {
        val selectedAnswer = selectedButton.text.toString()
        if (selectedAnswer == correctAnswer) {
            score += pointsPerCorrectAnswer[difficulty] ?: 0
            correctAnswersCount++
        }

        currentQuestionIndex++
        if (currentQuestionIndex < numberOfQuestions) {
            displayQuestion()
        } else {
            Toast.makeText(this, "All questions answered. Press 'Finish' to complete the quiz.", Toast.LENGTH_SHORT).show()
            finishButton.visibility = Button.VISIBLE
            quizTimer?.cancel()
        }
    }

    private fun navigateToResults() {
        quizTimer?.cancel()

        // Calculate actual time taken
        val elapsedTime = (System.currentTimeMillis() - startTime) / 1000  // Time in seconds

        val intent = Intent(this, ResultsActivity::class.java).apply {
            putExtra("SCORE", score)
            putExtra("DIFFICULTY", difficulty)
            putExtra("NUM_QUESTIONS", numberOfQuestions)
            putExtra("CATEGORY_NAME", categoryName)
            putExtra("QUESTION_TYPE", questionType)
            putExtra("TIME_TAKEN", elapsedTime)  // Pass time taken in seconds
            putExtra("CORRECT_ANSWERS", correctAnswersCount)
        }
        startActivity(intent)
        finish()
    }
}


