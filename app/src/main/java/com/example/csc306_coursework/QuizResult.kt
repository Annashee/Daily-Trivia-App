package com.example.csc306_coursework


data class QuizResult(
    val category: String = "",
    val timeTaken: String = "",
    val numQuestions: Int = 0,
    val difficulty: String = "",
    val quizType: String = "",
    val score: Int = 0,
    val dateTime: String = "",
    val correctAnswers: String = ""
)

