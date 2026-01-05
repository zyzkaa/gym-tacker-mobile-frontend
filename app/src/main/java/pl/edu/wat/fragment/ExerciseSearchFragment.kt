package pl.edu.wat.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import androidx.constraintlayout.widget.ConstraintSet
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch
import pl.edu.wat.adapter.ExerciseSearchAdapter
import pl.edu.wat.data.Muscle
import pl.edu.wat.data.SearchExercisesRequest
import pl.edu.wat.databinding.ExerciseSearchFragmentBinding
import pl.edu.wat.network.RetrofitClient

class ExerciseSearchFragment: Fragment() {
    private var _binding: ExerciseSearchFragmentBinding? = null
    private val binding get() = _binding!!
    private val api = RetrofitClient.api
    private lateinit var adapter: ExerciseSearchAdapter
    private var currentSearch: String = ""
    private var currentMuscles: List<Int> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ExerciseSearchFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun addMuscleFilters(){
        val chipGroup = ChipGroup(requireContext()).apply {
            id = View.generateViewId()
            isSingleSelection = false
            isSingleLine = true
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        chipGroup.setOnCheckedStateChangeListener{group, checkIds ->
            currentMuscles = checkIds.mapNotNull { id ->
                (group.findViewById<Chip>(id)?.tag as? Int)
            }

            Log.d("current chip", currentMuscles.toString())
            searchExercises()
        }

        val horizontalScrollView = HorizontalScrollView(requireContext()).apply {
            id = View.generateViewId()
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            addView(chipGroup)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val muscles = api.getMuscles()
            muscles.map {
                    m ->
                    val resId = requireContext().resources.getIdentifier(m.name, "string", requireContext().packageName)
                    m.name = if (resId != 0) requireContext().getString(resId) else m.name
                }
            muscles.sortedBy { m -> m.name }
                .forEach { m ->
                    val chip = Chip(requireContext()).apply {
                        text = m.name
                        tag = m.id
                        isCheckable = true
                    }
                    chipGroup.addView(chip)
                }
        }

        val container = binding.container
        container.addView(horizontalScrollView)

        val set = ConstraintSet()
        set.clone(container)
        set.connect(
            horizontalScrollView.id, ConstraintSet.TOP,
            binding.chipGroupAnchor.id, ConstraintSet.BOTTOM, 0
        )
        set.connect(
            horizontalScrollView.id, ConstraintSet.START,
            ConstraintSet.PARENT_ID, ConstraintSet.START
        )
        set.connect(
            horizontalScrollView.id, ConstraintSet.END,
            ConstraintSet.PARENT_ID, ConstraintSet.END
        )
        set.connect(
            binding.resultsRecycler.id, ConstraintSet.TOP,
            horizontalScrollView.id, ConstraintSet.BOTTOM, 8
        )
        set.applyTo(container)
    }

    private fun searchExercises(){
        val request = SearchExercisesRequest(currentSearch, currentMuscles)
        viewLifecycleOwner.lifecycleScope.launch {
            val exercises = api.searchExercises(request)
            Log.e("exercises", exercises.toString())

            val ctx = requireContext()
            val localized = exercises.map { e ->
                val localizedMuscles = e.muscles.map { m ->
                    val resId = ctx.resources.getIdentifier(m.name, "string", ctx.packageName)
                    val muscleName = if (resId != 0) ctx.getString(resId) else m.name
                    m.copy(name = muscleName)
                }
                e.copy(muscles = localizedMuscles)
            }

            adapter.updateData(localized)
        }
    }

    private fun initalizeRecyclerView(){
        adapter = ExerciseSearchAdapter(emptyList(), {
            e ->
            val result = Bundle().apply {
                putParcelable("exercise", e)
            }
            parentFragmentManager.setFragmentResult("exercise_key", result)
            parentFragmentManager.popBackStack()
        })

        binding.resultsRecycler.adapter = adapter
        binding.resultsRecycler.layoutManager = LinearLayoutManager(requireContext())
    }


    private fun initializeButtons(){
        binding.searchButton.setOnClickListener {
            currentSearch = binding.searchEditText.text.toString()
            searchExercises()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initalizeRecyclerView()
        initializeButtons()
        addMuscleFilters()
    }
}