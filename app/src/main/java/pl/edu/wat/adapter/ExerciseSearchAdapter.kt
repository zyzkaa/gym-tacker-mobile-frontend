package pl.edu.wat.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import pl.edu.wat.R
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.withContext
import pl.edu.wat.data.Exercise

class ExerciseSearchAdapter(private var exercises: List<Exercise>, private val onExerciseClick: (Exercise) -> Unit)
    : RecyclerView.Adapter<ExerciseSearchAdapter.ExerciseHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ExerciseHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.exercise_search_item, parent, false)
        return ExerciseHolder(view)
    }

    override fun onBindViewHolder(
        holder: ExerciseHolder,
        position: Int,
    ) {
        val exercise = exercises[position]
        holder.exerciseName.text = exercise.name

        if (exercise.muscles.isNotEmpty()) {
            val musclesString = exercise.muscles.joinToString(", ") { it.name }
            holder.muscles.visibility = View.VISIBLE
            holder.muscles.text = musclesString
        } else {
            holder.muscles.visibility = View.GONE
        }

        holder.itemView.setOnClickListener{
            onExerciseClick(exercise)
        }
    }

    override fun getItemCount(): Int {
        return exercises.size
    }

    class ExerciseHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val exerciseName : TextView = view.findViewById(R.id.exerciseName)
        val muscles : TextView = view.findViewById(R.id.exerciseMuscles)
    }

    fun updateData(newItems: List<Exercise>) {
        exercises = newItems
        notifyDataSetChanged()
    }
}