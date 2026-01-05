package pl.edu.wat.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import pl.edu.wat.R
import pl.edu.wat.adapter.DayCreatorAdapter
import pl.edu.wat.data.DayWithData
import pl.edu.wat.data.Exercise
import pl.edu.wat.data.ExerciseWithDayData
import pl.edu.wat.databinding.DayCreatorFragmentBinding
import kotlin.getValue

class DayCreatorFragment : Fragment() {
    private var _binding: DayCreatorFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: DayCreatorAdapter
    private val exerciseList = mutableListOf<ExerciseWithDayData>()
    private val args: DayCreatorFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DayCreatorFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun initalizeRecyclerView(){
        adapter = DayCreatorAdapter(exerciseList)

        binding.recycler.adapter = adapter
        binding.recycler.layoutManager = LinearLayoutManager(requireContext())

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
        itemTouchHelper.attachToRecyclerView(binding.recycler)
    }

    private fun initializeDayInput(){
        val items = resources.getStringArray(R.array.days_of_week)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, items)
        binding.dayAutoComplete.setAdapter(adapter)
    }

    private fun checkSave(): Boolean{
        if(binding.nameEditText.text.isNullOrBlank()){
            binding.nameInputLayout.error = getString(R.string.error_title)
            binding.nameEditText.requestFocus()
            return false
        }

        if (exerciseList.isEmpty()) {
            Snackbar.make(binding.root, getString(R.string.error_exercise), Snackbar.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun initializeButtons(){
        binding.addButton.setOnClickListener {
            val action = DayCreatorFragmentDirections.dayToSearch()
            findNavController().navigate(action)
        }

        binding.saveButton.setOnClickListener {
            if(!checkSave()) return@setOnClickListener
            val labels = resources.getStringArray(R.array.days_of_week)
            val selectedDay: Int? = binding.dayAutoComplete.text?.toString()?.let { label ->
                val idx = labels.indexOf(label)
                if (idx >= 0) idx else null
            }

            args.day?.let { dayData ->
                dayData.weekday = selectedDay
                dayData.name = binding.nameEditText.text.toString()
                parentFragmentManager.popBackStack()
                return@setOnClickListener
            }

            val dayData = DayWithData(
                binding.nameEditText.text.toString(),
                selectedDay,
                exerciseList)

            dayData.exercises.forEach { e -> Log.e("day data", e.position.toString()) }

            val result = Bundle().apply {
                putParcelable("day", dayData)
            }
            parentFragmentManager.setFragmentResult("day_key", result)
            parentFragmentManager.popBackStack()
        }
    }
    
    private fun initializeExerciseReciever(){
        parentFragmentManager.setFragmentResultListener("exercise_key", viewLifecycleOwner) {_, bundle ->
            val exercise = bundle.getParcelable<Exercise>("exercise")
            exerciseList.add(ExerciseWithDayData(exercise!!, 0, 0, exerciseList.lastIndex))
        }
    }

    private fun initializeExistingData(){
        val dayData = args.day ?: return

        exerciseList.addAll(dayData.exercises)
        adapter.notifyDataSetChanged()

        binding.nameEditText.setText(dayData.name)

        dayData.weekday?.let { wk ->
            val labels = resources.getStringArray(R.array.days_of_week)
            val label = labels.getOrNull(wk) ?: return@let
            binding.dayAutoComplete.setText(label, false)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initalizeRecyclerView()
        initializeButtons()
        initializeDayInput()
        initializeExerciseReciever()
        initializeExistingData()
    }
}