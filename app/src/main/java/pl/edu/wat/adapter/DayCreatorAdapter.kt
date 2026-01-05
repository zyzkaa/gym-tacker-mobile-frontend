package pl.edu.wat.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import pl.edu.wat.R
import pl.edu.wat.data.ExerciseWithDayData

class DayCreatorAdapter(private var exercises: MutableList<ExerciseWithDayData>)
    : RecyclerView.Adapter<DayCreatorAdapter.DayCreatorHolder>(){

    class DayCreatorHolder(val view: View) : RecyclerView.ViewHolder(view){
        val title : TextView = view.findViewById(R.id.textView)
        val sets : TextInputEditText = view.findViewById(R.id.setsText)
        val reps : TextInputEditText = view.findViewById(R.id.repsText)
        val setsLayout : TextInputLayout = view.findViewById(R.id.setsInput)
        val repsLayout : TextInputLayout = view.findViewById(R.id.repsInput)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayCreatorHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.day_creator_item, parent, false)
        return DayCreatorHolder(view)
    }

    private fun setTextWithoutAnimation(
        holder: DayCreatorHolder,
        exerciseData: ExerciseWithDayData
    ){
        holder.setsLayout.isHintAnimationEnabled = false
        holder.repsLayout.isHintAnimationEnabled = false

        holder.sets.setText(exerciseData.sets.toString())
        holder.reps.setText(exerciseData.reps.toString())

        holder.setsLayout.isHintAnimationEnabled = true
        holder.repsLayout.isHintAnimationEnabled = true
    }

    override fun onBindViewHolder(holder: DayCreatorHolder, position: Int) {
        val exerciseData = exercises[position]
        exerciseData.position = position + 1
        holder.title.text = exerciseData.exercise.name

        setTextWithoutAnimation(holder, exerciseData)

        holder.sets.doAfterTextChanged {
            exercises[position].sets = it?.toString()?.toIntOrNull() ?: 0
        }

        holder.reps.doAfterTextChanged {
            exercises[position].reps = it?.toString()?.toIntOrNull() ?: 0
        }
    }

    fun removeData(position: Int){
        exercises.removeAt(position)
        notifyItemRemoved(position)
    }

    override fun getItemCount(): Int {
        return exercises.size
    }
}