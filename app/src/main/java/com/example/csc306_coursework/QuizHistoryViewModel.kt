package com.example.csc306_coursework

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class QuizHistoryViewModel(private val context: Context) : ViewModel() {

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences("quiz_history", Context.MODE_PRIVATE)
    private val _quizHistory = MutableLiveData<MutableList<QuizHistoryEntry>>()
    val quizHistory: LiveData<MutableList<QuizHistoryEntry>> get() = _quizHistory

    init {
        loadQuizHistory()
    }

    // Load quiz history from SharedPreferences
    private fun loadQuizHistory() {
        val json = sharedPreferences.getString("quiz_history_list", "[]")
        val type = object : TypeToken<MutableList<QuizHistoryEntry>>() {}.type
        val historyList: MutableList<QuizHistoryEntry> = Gson().fromJson(json, type)
        _quizHistory.value = historyList
    }

    // Save quiz history to SharedPreferences
    private fun saveQuizHistory(historyList: MutableList<QuizHistoryEntry>) {
        val json = Gson().toJson(historyList)
        sharedPreferences.edit().putString("quiz_history_list", json).apply()
    }

    // Add a new quiz history entry and update LiveData
    fun addQuizHistoryEntry(entry: QuizHistoryEntry) {
        val historyList = _quizHistory.value ?: mutableListOf()
        historyList.add(entry)
        _quizHistory.value = historyList
        saveQuizHistory(historyList)  // Persist the updated history list
    }
}
