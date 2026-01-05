package pl.edu.wat.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import pl.edu.wat.R
import pl.edu.wat.adapter.PlanCreatorAdapter
import pl.edu.wat.data.DayWithData
import pl.edu.wat.databinding.PlanCreatorFragmentBinding
import pl.edu.wat.viewmodel.PlanCreatorViewModel
import pl.edu.wat.viewmodel.PlanCreatorViewModel.ValidationError

class PlanCreatorFragment : Fragment() {

    private var _binding: PlanCreatorFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: PlanCreatorAdapter
    private val viewModel: PlanCreatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = PlanCreatorFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun initalizeRecyclerView(){
        adapter = PlanCreatorAdapter(mutableListOf()) { item ->
            val action = PlanCreatorFragmentDirections.planToDayCreator(day = item)
            findNavController().navigate(action)
        }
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
                viewModel.removeAt(position)
            }
        }

        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(binding.recycler)
    }

    private fun initializeSwitch(){
        val onText = getString(R.string.is_public_text)
        val offText = getString(R.string.is_private_text)
        val label = binding.publicLabel
        binding.publicSwitch.setOnCheckedChangeListener { _, isChecked  ->
            if(isChecked) label.text = onText else label.text = offText
        }
    }

    private fun initializeButtons() {
        binding.addButton.setOnClickListener {
            val action = PlanCreatorFragmentDirections.planToDayCreator(day = null)
            findNavController().navigate(action)
        }

        binding.saveButton.setOnClickListener {
            when (viewModel.validate(binding.nameEditText.text.toString())) {
                null -> {
                    viewModel.savePlan(
                        binding.nameEditText.text.toString(),
                        binding.descEditText.text.toString(),
                        binding.publicSwitch.isSelected
                    )
                    requireActivity().finish()
                }

                ValidationError.EMPTY_NAME -> {
                    binding.nameInputLayout.error = getString(R.string.error_title)
                    binding.nameEditText.requestFocus()
                }

                ValidationError.EMPTY_DAYS -> {
                    Snackbar.make(
                        binding.root,
                        getString(R.string.error_day),
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun initializeDayReciever(){
        parentFragmentManager.setFragmentResultListener("day_key", viewLifecycleOwner) {_, bundle ->
            val day = bundle.getParcelable<DayWithData>("day")
            if(day == null) return@setFragmentResultListener
            viewModel.addDay(day)
        }
    }

    private fun initializeList(){
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.days.collect { newList ->
                adapter.submitList(newList)
            }
        }
    }

    private fun initializeEvents(){
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.events.collect { ev ->
                when (ev) {
                    is PlanCreatorViewModel.Event.GoToDetails -> {
                        val action = PlanCreatorFragmentDirections.planCreatorToDetails(ev.idx)
                        findNavController().navigate(action)
                    }
                    is PlanCreatorViewModel.Event.ShowError ->
                        Snackbar.make(binding.root, ev.message ?: getString(R.string.error), Snackbar.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initalizeRecyclerView()
        initializeButtons()
        initializeDayReciever()
        initializeSwitch()
        initializeList()
        initializeEvents()
    }
}