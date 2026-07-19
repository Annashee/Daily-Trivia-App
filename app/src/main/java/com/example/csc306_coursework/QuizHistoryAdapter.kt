package com.example.csc306_coursework

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class QuizHistoryAdapter(private var quizHistoryList: MutableList<QuizHistoryEntry>) :
    RecyclerView.Adapter<QuizHistoryAdapter.QuizHistoryViewHolder>() {

    inner class QuizHistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val categoryTextView: TextView = itemView.findViewById(R.id.category_text_view)
        val timeChosenTextView: TextView = itemView.findViewById(R.id.time_taken_text_view)
        val numQuestionsTextView: TextView = itemView.findViewById(R.id.num_questions_text_view)
        val difficultyTextView: TextView = itemView.findViewById(R.id.difficulty_text_view)
        val quizTypeTextView: TextView = itemView.findViewById(R.id.quiz_type_text_view)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizHistoryViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_quiz_history, parent, false)
        return QuizHistoryViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: QuizHistoryViewHolder, position: Int) {
        val currentQuiz = quizHistoryList[position]
        holder.categoryTextView.text = "Category: ${currentQuiz.category}"
        holder.timeChosenTextView.text = "Time: ${currentQuiz.timeChosen}"
        holder.numQuestionsTextView.text = "Questions: ${currentQuiz.numQuestions}"
        holder.difficultyTextView.text = "Difficulty: ${currentQuiz.difficulty}"
        holder.quizTypeTextView.text = "Type: ${currentQuiz.quizType}"
    }

    override fun getItemCount(): Int {
        return quizHistoryList.size
    }

    fun setQuizHistoryData(newList: List<QuizHistoryEntry>) {
        quizHistoryList.clear()
        quizHistoryList.addAll(newList)
        notifyDataSetChanged()
    }
}
