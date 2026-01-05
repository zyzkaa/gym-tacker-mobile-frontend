package pl.edu.wat.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageButton
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import pl.edu.wat.R
import pl.edu.wat.data.ExerciseWithWorkoutData
import pl.edu.wat.data.WorkoutSet
import java.math.BigDecimal

class WorkoutExerciseAdapter(private var exercises: MutableList<ExerciseWithWorkoutData>)
    : RecyclerView.Adapter<WorkoutExerciseAdapter.ExerciseHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ExerciseHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.workout_exercise_item, parent, false)
        return ExerciseHolder(view)
    }

    override fun onBindViewHolder(
        holder: ExerciseHolder,
        position: Int,
    ) {
        val exerciseData = exercises[position]
        val exercise = exerciseData.exercise
        holder.exerciseName.text = exercise.name

        val ctx = holder.itemView.context
        val musclesLocalized = exercise.muscles.map {
            val resId = ctx.resources.getIdentifier(it.name, "string", ctx.packageName)
            if (resId != 0) ctx.getString(resId) else it.name
        }
        holder.muscles.text = musclesLocalized.joinToString(", ")

        holder.recycler.layoutManager = LinearLayoutManager(ctx)
        val adapter = SetAdapter(exerciseData.sets)
        holder.recycler.adapter = adapter

        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.layoutPosition
                adapter.removeData(position)
            }
        }

        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(holder.recycler)

        holder.addSetButton.setOnClickListener {
            if(exerciseData.sets.isEmpty()){
                exerciseData.sets.add(WorkoutSet(0, 0.0))
                adapter.notifyItemInserted(0)
                return@setOnClickListener
            }

            val lastSet = exerciseData.sets.last()
            val lastIdx = exerciseData.sets.size
            exerciseData.sets.add(lastIdx - 1, WorkoutSet(
                lastSet.reps,
                lastSet.weight
            ))
            adapter.notifyItemInserted(lastIdx)
        }
    }

    override fun getItemCount(): Int {
        return exercises.size
    }

    class ExerciseHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val exerciseName: TextView = view.findViewById(R.id.exerciseName)
        val muscles: TextView = view.findViewById(R.id.exerciseMuscles)
        val recycler: RecyclerView = view.findViewById(R.id.recycler)
        val addSetButton: AppCompatImageButton = view.findViewById(R.id.addSetButton)
    }

    fun removeData(position: Int){
        exercises.removeAt(position)
        notifyItemRemoved(position)
    }
}

class SetAdapter(private var sets: MutableList<WorkoutSet>)
    : RecyclerView.Adapter<SetAdapter.SetHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SetHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.set_item, parent, false)
        return SetHolder(view)
    }


    fun Double.toPrettyString(): String =
        BigDecimal.valueOf(this).stripTrailingZeros().toPlainString()

    override fun onBindViewHolder(
        holder: SetHolder,
        position: Int,
    ) {
        var set = sets[position]
        holder.setNumberText.text = (position + 1).toString()
        holder.repsInput.setText(set.reps.toString())
        holder.weightInput.setText(set.weight.toPrettyString())

        holder.repsInput.doAfterTextChanged {
            set.reps = it?.toString()?.toIntOrNull() ?: 0
        }

        holder.weightInput.doAfterTextChanged {
            set.weight = it?.toString()?.toDoubleOrNull() ?: 0.0
        }
    }

    override fun getItemCount(): Int {
        return sets.size
    }

    class SetHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val setNumberText: TextView = view.findViewById(R.id.setNumberText)
        val weightInput: TextInputEditText = view.findViewById(R.id.weightText)
        val repsInput: TextInputEditText = view.findViewById(R.id.repsText)
    }

    fun removeData(position: Int){
        sets.removeAt(position)
        notifyItemRemoved(position)
    }
}

