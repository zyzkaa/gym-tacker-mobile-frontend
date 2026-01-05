package pl.edu.wat.fragment

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import pl.edu.wat.R
import pl.edu.wat.activity.WorkoutActivity
import pl.edu.wat.data.ShortWorkoutResponse
import pl.edu.wat.databinding.WorkoutsFragmentBinding
import pl.edu.wat.network.RetrofitClient
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.reflect.KClass

class WorkoutsFragment : Fragment() {
    private var _binding: WorkoutsFragmentBinding? = null
    private val binding get() = _binding!!
    private val api = RetrofitClient.api
    private val workouts = mutableListOf<ShortWorkoutResponse>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = WorkoutsFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun initalizeRecyclerView(){
        val recycler = binding.recycler
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = object : RecyclerView.Adapter<VH>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.workouts_item, parent, false)
                return VH(view)
            }

            override fun onBindViewHolder(holder: VH, position: Int) {
                val workout = workouts[position]
                val dateTime = LocalDateTime
                    .parse(workout.date, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    .toLocalDate()
                    .format(DateTimeFormatter.ISO_DATE)
                val title = if (!workout.dayName.isBlank()) "${workout.dayName} • ${dateTime}" else dateTime
                Log.e("date", dateTime)
                holder.title.text = title
                holder.subtitle1.text = workout.planName?.takeIf { it.isNotBlank() } ?: ""
                holder.subtitle2.text = workout.exercises.joinToString(", ")
                holder.itemView.setOnClickListener {
                    val intent = Intent(context, WorkoutActivity::class.java).apply {
                        putExtra("start", "workoutDetails")
                        putExtra("workoutId", workout.id)
                    }
                    startActivity(intent)
                }
            }

            override fun getItemCount() = workouts.size
        }
    }

    private class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.title)
        val subtitle1: TextView = view.findViewById(R.id.subtitle1)
        val subtitle2: TextView = view.findViewById(R.id.subtitle2)
    }

    private fun fetchWorkouts(){
        lifecycleScope.launch {
            val fetchedWorkouts = api.getWorkoutsHistory(10, 0)
            workouts.clear()
            workouts.addAll(fetchedWorkouts.workouts.sortedByDescending { w ->
                LocalDateTime
                    .parse(w.date, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    .toLocalDate()
            })
            binding.recycler.adapter!!.notifyDataSetChanged()
        }
    }

    private fun initializeButtons(){
        binding.fab.setOnClickListener { v ->
            val popup = PopupMenu(requireContext(), v)
            popup.menuInflater.inflate(R.menu.workouts_menu, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_custom_workout -> { goToActivity(WorkoutActivity::class, "planChoice"); true }
                    R.id.action_plan_workout -> { ; true }
                    else -> false
                }
            }
            popup.show()
        }
    }

    override fun onResume(){
        super.onResume()
        fetchWorkouts()
    }

    private fun goToActivity(activityClass: KClass<out Activity>, startingFragment: String){
        val intent = Intent(requireContext(), activityClass.java)
//        intent.putExtra("start", startingFragment)
        startActivity(intent)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initalizeRecyclerView()
        initializeButtons()
    }

}