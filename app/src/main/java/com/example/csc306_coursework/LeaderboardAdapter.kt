package com.example.csc306_coursework

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Adapter for Leaderboard RecyclerView
class LeaderboardAdapter(private var leaderboard: List<LeaderboardEntry>) : RecyclerView.Adapter<LeaderboardAdapter.LeaderboardViewHolder>() {

    // This function is used to update the adapter's data (when new data comes in from Firestore)
    fun updateLeaderboard(newLeaderboard: List<LeaderboardEntry>) {
        leaderboard = newLeaderboard
        notifyDataSetChanged() // Notify the adapter that the data has changed
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LeaderboardViewHolder {
        // Inflate the leaderboard item layout
        val view = LayoutInflater.from(parent.context).inflate(R.layout.leaderboard_item, parent, false)
        return LeaderboardViewHolder(view)
    }

    override fun onBindViewHolder(holder: LeaderboardViewHolder, position: Int) {
        val entry = leaderboard[position]
        holder.rankTextView.text = entry.rank.toString()
        holder.nameTextView.text = entry.username
        holder.scoreTextView.text = entry.totalScore.toString()
    }

    override fun getItemCount(): Int {
        return leaderboard.size
    }

    class LeaderboardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rankTextView: TextView = itemView.findViewById(R.id.rank)
        val nameTextView: TextView = itemView.findViewById(R.id.player_name)
        val scoreTextView: TextView = itemView.findViewById(R.id.score)
    }
}
