package pl.edu.wat.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import pl.edu.wat.R
import pl.edu.wat.data.DayWithData

class PlanCreatorAdapter(
    private var days: MutableList<DayWithData>,
    private val onItemClick: (DayWithData) -> Unit
) : RecyclerView.Adapter<PlanCreatorAdapter.PlanCreatorHolder>(){

    class PlanCreatorHolder(val view: View) : RecyclerView.ViewHolder(view){
        val title : TextView = view.findViewById(R.id.titleText)
        val day : TextView = view.findViewById(R.id.dayText)
        val exercises : TextView = view.findViewById(R.id.exercisesLine)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlanCreatorHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.plan_creator_item, parent, false)
        return PlanCreatorHolder(view)
    }

    object DIFF : DiffUtil.ItemCallback<DayWithData>() {
        override fun areItemsTheSame(o: DayWithData, n: DayWithData) = o.name == n.name
        override fun areContentsTheSame(o: DayWithData, n: DayWithData) = o == n
    }

    override fun onBindViewHolder(holder: PlanCreatorHolder, position: Int) {
        val dayData = days[position]
        holder.title.text = dayData.name
        val labels = holder.itemView.resources.getStringArray(R.array.days_of_week)
        holder.day.text = if(dayData.weekday == null) "" else labels[dayData.weekday!!]
        holder.exercises.text = dayData.exercises.joinToString(", ") { it.exercise.name }

        holder.itemView.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) onItemClick(days[pos])
        }
    }

//    fun removeData(position: Int){
//        days.removeAt(position)
//        notifyItemRemoved(position)
//    }

    fun submitList(newList: List<DayWithData>){
        days.clear()
        days.addAll(newList)
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return days.size
    }
}