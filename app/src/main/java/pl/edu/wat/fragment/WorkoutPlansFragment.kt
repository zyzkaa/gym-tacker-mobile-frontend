package pl.edu.wat.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import pl.edu.wat.R
import pl.edu.wat.adapter.WorkoutPlansAdapter
import pl.edu.wat.databinding.WorkoutPlanChoiceFragmentBinding
import pl.edu.wat.network.RetrofitClient

class WorkoutPlansFragment : Fragment() {
    private var _binding: WorkoutPlanChoiceFragmentBinding? = null
    private val binding get() = _binding!!
    private val api = RetrofitClient.api
    private lateinit var adapter : WorkoutPlansAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = WorkoutPlanChoiceFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun fetchPlans(){
        lifecycleScope.launch {
            val fetchedPlans = api.getMyPlans()
            adapter.submitPlans(fetchedPlans)
        }
    }

    private fun initalizeRecyclerView(){
        val recycler = binding.recycler
        adapter = WorkoutPlansAdapter(
            onPlanClick = {},
            onDayClick = {dayId  ->
                val action = WorkoutPlansFragmentDirections.planChoiceToWorkout(dayId = dayId)
                val options = navOptions {
                    popUpTo(R.id.workout) { inclusive = true }
                }
                findNavController().navigate(action, options)
            }
        )
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initalizeRecyclerView()
        fetchPlans()
    }
}