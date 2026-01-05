package pl.edu.wat.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import pl.edu.wat.adapter.WorkoutExerciseAdapter
import pl.edu.wat.data.ExerciseWithDayData
import pl.edu.wat.data.ExerciseWithWorkoutData
import pl.edu.wat.data.WorkoutRequest
import pl.edu.wat.data.WorkoutSet
import pl.edu.wat.databinding.WorkoutTrackFragmentBinding
import pl.edu.wat.network.RetrofitClient
import java.time.LocalDateTime

class WorkoutTrackFragment : Fragment() {
    private var _binding: WorkoutTrackFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: WorkoutExerciseAdapter
    private val exerciseList = mutableListOf<ExerciseWithWorkoutData>()
    private val api = RetrofitClient.api
    private val args: WorkoutTrackFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = WorkoutTrackFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun fetchDay(){
        if(args.dayId == -1) return

        lifecycleScope.launch {
            val data = api.getDayData(args.dayId)
            initializeText(data.name)
            mapExercises(data.exercises)
        }
    }

    private fun initializeText(name: String){
        binding.nameText.text = name
    }

    private fun mapExercises(exercises: List<ExerciseWithDayData>){
        exerciseList.addAll(exercises.map {
            val sets = List(it.sets) {
                idx -> WorkoutSet(
                    it.reps,
                    0.0
                )
            }

            ExerciseWithWorkoutData(
                it.exercise,
                it.position,
                sets.toMutableList()
            )
        })
        exercises.forEach { e ->
            Log.e("order", e.exercise.name + " " + e.position)
        }
        adapter.notifyDataSetChanged()
    }

    private fun initializeRecyclerView(){
        adapter = WorkoutExerciseAdapter(exerciseList)
        binding.recycler.adapter = adapter
        binding.recycler.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun initializeButtons(){
        binding.saveButton.setOnClickListener {
            lifecycleScope.launch {
                try{
                    val workoutId = api.addWorkout(mapToRequest())
                    requireActivity().finish()
                } catch (e: Exception){

                }
            }
        }
    }

    private fun mapToRequest(): WorkoutRequest{
        return WorkoutRequest(
            LocalDateTime.now().toString(),
            dayId = args.dayId.takeIf { it != -1 },
            exerciseList.map { e ->
                WorkoutRequest.Exercise(
                    e.exercise.id,
                    e.order,
                    e.sets.mapIndexed { index, set ->
                        WorkoutRequest.Set(
                            index,
                            set.reps,
                            set.weight
                        )
                    }
                )
            }
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fetchDay()
        initializeRecyclerView()
        initializeButtons()
    }
}