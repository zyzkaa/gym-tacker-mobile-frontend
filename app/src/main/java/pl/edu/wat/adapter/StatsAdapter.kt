package pl.edu.wat.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import pl.edu.wat.R
import pl.edu.wat.data.ExerciseRecordResponse
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class StatsAdapter(private var records: List<ExerciseRecordResponse>)
    : RecyclerView.Adapter<StatsAdapter.RecordHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecordHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.exercise_record_item, parent, false)
        return RecordHolder(view)
    }

    override fun onBindViewHolder(
        holder: RecordHolder,
        position: Int,
    ) {
        val record = records[position]
        val dateTime = LocalDateTime
            .parse(record.date, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            .toLocalDate()
            .format(DateTimeFormatter.ISO_DATE)
        holder.date.text = dateTime
        holder.setsLayout.removeAllViews()
        val ctx = holder.itemView.context
        record.sets
            .sortedBy { it.number }
            .forEachIndexed { idx, s ->
            holder.setsLayout.addView(
                makeSetView(ctx, order = s.number, weight = s.weight, reps = s.reps)
            )
        }
    }

    private fun Int.dp(context: android.content.Context): Int =
        (this * context.resources.displayMetrics.density).toInt()

    private val weightFormat by lazy {
        java.text.DecimalFormat("#.##").apply {
            decimalFormatSymbols = java.text.DecimalFormatSymbols(java.util.Locale("pl", "PL"))
        }
    }

    private fun makeSetView(
        context: android.content.Context,
        order: Int,
        weight: Double,
        reps: Int
    ): TextView {
        val tv = TextView(context)
        val hPad = 1.dp(context)
        val vPad = 1.dp(context)

        tv.text = "$order. ${weightFormat.format(weight)} kg × $reps"
        tv.textSize = 16f
        tv.setPadding(hPad, vPad, hPad, vPad)

        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 2.dp(context)
            bottomMargin = 2.dp(context)
        }
        tv.layoutParams = lp
        return tv
    }

    override fun getItemCount(): Int {
        return records.size
    }

    class RecordHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val date : TextView = view.findViewById(R.id.dateText)
        val setsLayout : LinearLayout = view.findViewById(R.id.setsLayout)
    }

    fun updateData(newItems: List<ExerciseRecordResponse>) {
        records = newItems
        notifyDataSetChanged()
    }

    fun clear(){
        records = emptyList<ExerciseRecordResponse>()
        notifyDataSetChanged()
    }
}