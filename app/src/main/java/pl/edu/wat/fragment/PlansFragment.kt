package pl.edu.wat.fragment

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import pl.edu.wat.R
import pl.edu.wat.activity.PlanActivity
import pl.edu.wat.data.ShortPlanResponse
import pl.edu.wat.databinding.PlansFragmentBinding
import pl.edu.wat.viewmodel.PlansViewModel
import kotlin.reflect.KClass

class PlansFragment : Fragment() {
    private var _binding: PlansFragmentBinding? = null
    private val binding get() = _binding!!
    private val plansList = mutableListOf<ShortPlanResponse>()
    private val viewModel: PlansViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = PlansFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun initalizeRecyclerView(){
        val recycler = binding.recycler
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = object : RecyclerView.Adapter<VH>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.plans_item, parent, false)
                return VH(view)
            }

            override fun onBindViewHolder(holder: VH, position: Int) {
                val plan = plansList[position]
                holder.title.text = plan.name
                holder.subtitle.text = viewModel.subtitleFor(plan)
                holder.itemView.setOnClickListener {
                    val intent = Intent(context, PlanActivity::class.java).apply {
                        putExtra("start", "planDetails")
                        putExtra("planId", plan.id)
                    }
                    startActivity(intent)
                }
            }
            override fun getItemCount() = plansList.size
        }
    }

    private class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.title)
        val subtitle: TextView = view.findViewById(R.id.subtitle)
    }

    private fun initializeButtons(){
        binding.fab.setOnClickListener { v ->
            val popup = PopupMenu(requireContext(), v)
            popup.menuInflater.inflate(R.menu.plans_menu, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_add_plan -> { goToActivity(PlanActivity::class); true }
                    R.id.action_find_plan -> { ; true }
                    R.id.action_generate_plan -> { ; true }
                    else -> false
                }
            }
            popup.show()
        }
    }

    private fun initializePlansFetch(){
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.plans.collectLatest { fetched ->
                plansList.clear()
                plansList.addAll(fetched)
                binding.recycler.adapter?.notifyDataSetChanged()
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initalizeRecyclerView()
        initializeButtons()
        initializePlansFetch()
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchPlans()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun goToActivity(activityClass: KClass<out Activity>){
        val intent = Intent(requireContext(), activityClass.java)
        startActivity(intent)
    }
}
