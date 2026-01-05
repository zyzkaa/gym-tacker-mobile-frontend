package pl.edu.wat.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import pl.edu.wat.data.ShortPlanResponse
import androidx.recyclerview.widget.RecyclerView
import pl.edu.wat.R
import pl.edu.wat.data.DayWithData


private sealed class Row {
    data class PlanRow(val plan: ShortPlanResponse) : Row()
    data class DayRow(val day: ShortPlanResponse.DayItem) : Row()
}

class WorkoutPlansAdapter(
    private val onPlanClick: (ShortPlanResponse) -> Unit = {},
    private val onDayClick: (dayId: Int) -> Unit = { _ -> }
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var expandedPlanId: Int? = null
    private val rows = mutableListOf<Row>()
    private val plans = mutableListOf<ShortPlanResponse>()

    fun submitPlans(list: List<ShortPlanResponse>) {
        plans.clear()
        plans.addAll(list)
        rows.clear()
        rows.addAll(list.map { Row.PlanRow(it) })
        expandedPlanId = null
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int) = when (rows[position]) {
        is Row.PlanRow -> 0
        is Row.DayRow  -> 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(parent.context)
        return if (viewType == 0) {
            val v = inf.inflate(R.layout.workout_plan_choice_item, parent, false)
            PlanVH(v)
        } else {
            val v = inf.inflate(R.layout.workout_plan_day_item, parent, false)
            DayVH(v)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is Row.PlanRow -> (holder as PlanVH).bind(row.plan) { toggle(row.plan) }
            is Row.DayRow  -> (holder as DayVH).bind(row.day.name) {
                onDayClick(row.day.dayId)
            }
        }
    }

    override fun getItemCount() = rows.size

    private fun toggle(plan: ShortPlanResponse) {
        if (expandedPlanId == plan.id) {
            collapseCurrent()
            onPlanClick(plan)
            return
        }
        if (expandedPlanId != null) collapseCurrent()

        val planPos = rows.indexOfFirst { it is Row.PlanRow && it.plan.id == plan.id }
        if (planPos == -1) return

        val insert = plan.days.map { Row.DayRow(day = it) }
        rows.addAll(planPos + 1, insert)
        notifyItemRangeInserted(planPos + 1, insert.size)
        expandedPlanId = plan.id

        onPlanClick(plan)
    }

    private fun collapseCurrent() {
        val id = expandedPlanId ?: return
        val planPos = rows.indexOfFirst { it is Row.PlanRow && it.plan.id == id }
        if (planPos == -1) { expandedPlanId = null; return }

        var removed = 0
        var i = planPos + 1
        while (i < rows.size && rows[i] is Row.DayRow) {
            rows.removeAt(i); removed++
        }
        if (removed > 0) notifyItemRangeRemoved(planPos + 1, removed)
        expandedPlanId = null
    }

    private class PlanVH(v: View) : RecyclerView.ViewHolder(v) {
        private val title: TextView = v.findViewById(R.id.title)
        fun bind(plan: ShortPlanResponse, onClick: () -> Unit) {
            title.text = plan.name
            itemView.setOnClickListener { onClick() }
        }
    }
    private class DayVH(v: View) : RecyclerView.ViewHolder(v) {
        private val day: TextView = v.findViewById(R.id.dayTitle)
        fun bind(name: String, onClick: () -> Unit) {
            day.text = name
            itemView.setOnClickListener { onClick() }
        }
    }
}
