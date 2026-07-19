package com.example.csc306_coursework

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.ScaleAnimation
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private lateinit var streakNumberTextView: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_home, container, false)

        val ogflowerButton: ImageButton = rootView.findViewById(R.id.game_button)
        val leaderboardButton: Button = rootView.findViewById(R.id.leaderboard_button)
        val pastquizzesButton: Button = rootView.findViewById(R.id.past_quizzes_button)
        streakNumberTextView = rootView.findViewById(R.id.streak_number)

        // Load the current streak
        updateStreak()

        // Define the animation
        val scaleAnimation = ScaleAnimation(
            1f, 1.2f,
            1f, 1.2f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        )
        scaleAnimation.duration = 300
        scaleAnimation.repeatCount = 0

        ogflowerButton.setOnClickListener {
            ogflowerButton.startAnimation(scaleAnimation)
            incrementStreak() // Update streak when quiz is played
            val intent = Intent(activity, CategoryActivity::class.java)
            startActivity(intent)
        }

        leaderboardButton.setOnClickListener {
            val intent = Intent(activity, LeaderboardActivity::class.java)
            startActivity(intent)
        }

        pastquizzesButton.setOnClickListener {
            val intent = Intent(activity, PastQuizzesActivity::class.java)
            startActivity(intent)
        }

        return rootView
    }

    private fun updateStreak() {
        val sharedPref = requireContext().getSharedPreferences("TriviaAppPrefs", Context.MODE_PRIVATE)
        val streakCount = sharedPref.getInt("streakCount", 0)
        streakNumberTextView.text = streakCount.toString()
    }

    private fun incrementStreak() {
        val sharedPref = requireContext().getSharedPreferences("TriviaAppPrefs", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()

        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val lastDate = sharedPref.getString("lastQuizDate", null)

        if (lastDate == null || isNextDay(lastDate, currentDate)) {
            // Increment streak if the last date is null or the current date is the next day
            val newStreakCount = sharedPref.getInt("streakCount", 0) + 1
            editor.putInt("streakCount", newStreakCount)
        } else if (lastDate != currentDate) {
            // Reset streak if a day was missed
            editor.putInt("streakCount", 1)
        }

        // Update the last quiz completion date
        editor.putString("lastQuizDate", currentDate)
        editor.apply()

        // Update the streak display
        updateStreak()
    }

    private fun isNextDay(lastDate: String, currentDate: String): Boolean {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val lastDateObj = dateFormat.parse(lastDate)
        val currentDateObj = dateFormat.parse(currentDate)

        val diff = currentDateObj.time - lastDateObj.time
        return diff in (1 * 24 * 60 * 60 * 1000)..(2 * 24 * 60 * 60 * 1000)
    }
}
