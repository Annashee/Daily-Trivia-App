package com.example.csc306_coursework

data class Question(
    val text: String,
    val correctAnswer: String,
    val options: List<String>,
    val type: String
)
