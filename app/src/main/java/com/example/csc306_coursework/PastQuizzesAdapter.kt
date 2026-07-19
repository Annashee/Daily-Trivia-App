package com.example.csc306_coursework

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PastQuizzesAdapter(private val quizResults: List<QuizResult>) :
    RecyclerView.Adapter<PastQuizzesAdapter.PastQuizViewHolder>() {

    // ViewHolder for individual quiz result items
    class PastQuizViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val categoryTextView: TextView = view.findViewById(R.id.category_text_view)
        val timeTakenTextView: TextView = view.findViewById(R.id.time_taken_text_view)
        val dateTimeTextView: TextView = view.findViewById(R.id.date_time_text_view) // New TextView for date/time
        val numQuestionsTextView: TextView = view.findViewById(R.id.num_questions_text_view)
        val difficultyTextView: TextView = view.findViewById(R.id.difficulty_text_view)
        val quizTypeTextView: TextView = view.findViewById(R.id.quiz_type_text_view)
        val scoreTextView: TextView = view.findViewById(R.id.score_text_view) // Added for score display
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PastQuizViewHolder {
        // Inflate the item layout for each quiz result
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_past_quiz, parent, false)
        return PastQuizViewHolder(view)
    }

    override fun onBindViewHolder(holder: PastQuizViewHolder, position: Int) {
        val quiz = quizResults[position]
        // Bind quiz data to the views
        holder.categoryTextView.text = "Category: ${quiz.category}"
        holder.timeTakenTextView.text = "Time Taken: ${quiz.timeTaken}"
        holder.dateTimeTextView.text = "Date and Time: ${quiz.dateTime}" // Bind the dateTime value
        holder.numQuestionsTextView.text = "Number of Questions: ${quiz.numQuestions}"
        holder.difficultyTextView.text = "Difficulty: ${quiz.difficulty}"
        holder.quizTypeTextView.text = "Quiz Type: ${quiz.quizType}"
        holder.scoreTextView.text = "Score: ${quiz.score}" // Bind score to TextView
    }

    override fun getItemCount(): Int = quizResults.size // Return the size of the quiz list
}