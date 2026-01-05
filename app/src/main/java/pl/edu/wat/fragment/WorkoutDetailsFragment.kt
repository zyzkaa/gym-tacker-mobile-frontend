package pl.edu.wat.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import kotlinx.coroutines.launch
import pl.edu.wat.R
import pl.edu.wat.data.WorkoutResponse
import pl.edu.wat.databinding.WorkoutDetailsFragmentBinding
import pl.edu.wat.databinding.WorkoutDetailsItemBinding
import pl.edu.wat.network.RetrofitClient
import java.math.BigDecimal
import java.sql.Date
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class WorkoutDetailsFragment : Fragment() {
    private var _binding: WorkoutDetailsFragmentBinding? = null
    private val binding get() = _binding!!
    private val api = RetrofitClient.api
    private val args: WorkoutDetailsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = WorkoutDetailsFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun fetchWorkout() {
        lifecycleScope.launch {
            val workout = api.getWorkoutData(args.workoutId)
            Log.e("plan", workout.toString())
            displayWorkout(workout)
        }
    }

    fun Double.toPrettyString(): String =
        BigDecimal.valueOf(this).stripTrailingZeros().toPlainString()

    private fun displayWorkout(workout: WorkoutResponse) {
        val dateTime = LocalDateTime
            .parse(workout.date, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            .toLocalDate()
            .format(DateTimeFormatter.ISO_DATE)
        binding.titleText.text = "${workout.dayName} ${dateTime}"
        binding.descText.text = workout.planName

        binding.exercisesContainer.removeAllViews()

        val exercisesSorted = workout.exercises.sortedBy { it.order }
        val labels = resources.getStringArray(R.array.days_of_week)

        val ctx = requireContext()
        for (exercise in exercisesSorted) {
            val localizedMuscles = exercise.exercise.muscles.map { m ->
                val resId = ctx.resources.getIdentifier(m.name, "string", ctx.packageName)
                if (resId != 0) ctx.getString(resId) else m.name
            }
            val subtitle = localizedMuscles.joinToString(", ")
            val body = exercise.sets.joinToString(separator = "\n") { s ->
                "${s.setNumber}. ${s.weight.toPrettyString()} kg × ${s.repetitions}"
            }
            addBlock(exercise.exercise.name, subtitle, body)
        }
    }

    private fun addBlock(title: String, subtitle: String, body: String) {
        val parent = binding.exercisesContainer
        val item = WorkoutDetailsItemBinding.inflate(layoutInflater, parent, true)
        item.title.text = title
        item.subtitle.text = subtitle
        item.body.text = body
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fetchWorkout()
    }
}