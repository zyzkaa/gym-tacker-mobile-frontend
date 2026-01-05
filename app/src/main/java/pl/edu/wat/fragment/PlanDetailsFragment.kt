package pl.edu.wat.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import kotlinx.coroutines.launch
import pl.edu.wat.R
import pl.edu.wat.data.PlanResponse
import pl.edu.wat.databinding.PlanDetailsFragmentBinding
import pl.edu.wat.databinding.PlanDetailsItemBinding
import pl.edu.wat.network.RetrofitClient

class PlanDetailsFragment : Fragment(){
    private var _binding: PlanDetailsFragmentBinding? = null
    private val binding get() = _binding!!
    private val api = RetrofitClient.api
    private val args: PlanDetailsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = PlanDetailsFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun fetchPlan() {
        lifecycleScope.launch {
            val plan = api.getPlanDetails(args.planId)
            Log.e("plan", plan.toString())
            displayPlan(plan)
        }
    }

    private fun initializeButtons() {
        binding.deleteButton.setOnClickListener {
            lifecycleScope.launch {
                api.removePlan(args.planId)
            }
        }
    }

    private fun displayPlan(plan: PlanResponse) {
        binding.titleText.text = plan.name
        val visibility = if (plan.isPublic) "Publiczny" else "Prywatny"
        binding.buttonsLayout.isVisible = plan.isOwner
        binding.descText.text = buildString {
            if (plan.description.isNotBlank()) appendLine(plan.description)
            append("Autor: ${plan.author.username}  •  $visibility")
        }

        binding.generatedContainer.removeAllViews()

        val daysSorted = plan.days
            .sortedWith(
                compareBy(nullsLast(naturalOrder<Int>())) {it.weekday}
            )

        Log.e("days sorted", daysSorted.toString())

        val labels = resources.getStringArray(R.array.days_of_week)

        for (day in daysSorted) {
            var dayTitle = day.name
            day.weekday?.let {dayTitle = dayTitle + " • " + labels[it]}
            val exercises = day.exercises.sortedBy { it.position }

            val body = buildString {
                exercises.forEachIndexed { index, it ->
                    val ex = it.exercise
                    val name = ex.name
                    val sets = it.sets
                    val reps = it.reps
                    val ord = it.position
                    append("${ord}. $name — $sets x $reps\n")
                }
            }

            addBlock(dayTitle, body.trimEnd())
        }
    }

    private fun addBlock(title: String, body: String) {
        val parent = binding.generatedContainer
        val item = PlanDetailsItemBinding.inflate(layoutInflater, parent, true)
        item.title.text = title
        item.body.text = body
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fetchPlan()
        initializeButtons()
    }
}