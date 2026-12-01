
package com.totimind.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.totimind.app.data.GameResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter(
    private var results: List<GameResult>,
    private val onDeleteClick: (GameResult) -> Unit,
    private val onEditClick: (GameResult) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val categoryText: TextView =
            itemView.findViewById(R.id.categoryText)

        val dateText: TextView =
            itemView.findViewById(R.id.dateText)

        val scoreText: TextView =
            itemView.findViewById(R.id.scoreText)

        val accuracyText: TextView =
            itemView.findViewById(R.id.accuracyText)

        val historyStarsText: TextView =
            itemView.findViewById(R.id.historyStarsText)

        val deleteButton: Button =
            itemView.findViewById(R.id.deleteButton)

        val editButton: Button =
            itemView.findViewById(R.id.editButton)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_game_history, parent, false)

        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: HistoryViewHolder,
        position: Int
    ) {
        val result = results[position]

        holder.categoryText.text = result.category

        val dateFormat = SimpleDateFormat(
            "dd MMM yyyy, HH:mm",
            Locale.getDefault()
        )

        holder.dateText.text =
            "Completed on: ${dateFormat.format(Date(result.completedAt))}"

        holder.scoreText.text =
            "${result.totalScore} / 1000"

        holder.accuracyText.text =
            "${result.accuracy}% Accuracy"

        holder.historyStarsText.text = when {
            result.accuracy >= 90 -> "⭐⭐⭐"
            result.accuracy >= 70 -> "⭐⭐"
            else -> "⭐"
        }

        holder.deleteButton.setOnClickListener {
            onDeleteClick(result)
        }

        holder.editButton.setOnClickListener {
            onEditClick(result)
        }
    }

    override fun getItemCount(): Int = results.size

    fun updateResults(newResults: List<GameResult>) {
        results = newResults
        notifyDataSetChanged()
    }
}
