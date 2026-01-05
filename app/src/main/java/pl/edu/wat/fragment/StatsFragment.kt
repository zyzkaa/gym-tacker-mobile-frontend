package pl.edu.wat.fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.core.content.ContextCompat
import androidx.core.view.isInvisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import pl.edu.wat.R
import pl.edu.wat.adapter.StatsAdapter
import pl.edu.wat.data.Exercise
import pl.edu.wat.data.ExerciseRecordResponse
import pl.edu.wat.databinding.StatsFragmentBinding
import pl.edu.wat.fragment.StatsFragment.TimePeriod.entries
import pl.edu.wat.viewmodel.StatsViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

class StatsFragment  : Fragment() {
    private var _binding: StatsFragmentBinding? = null
    private val binding get() = _binding!!
    private val viewModel: StatsViewModel by viewModels()
    private var isExerciseChosen: Boolean = false
    private lateinit var adapter: StatsAdapter
    private var lastSelectedExerciseId: Int? = null
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    private val startPeriod = TimePeriod.M3
    private var timeFilteredRecords = MutableStateFlow<List<ExerciseRecordResponse>>(emptyList())
    private var points = MutableStateFlow<List<Entry>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = StatsFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun initializeExerciseList(){
        viewModel.exercises.observe(viewLifecycleOwner) { list ->
            val arrayAdapter = MyArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, list)
            binding.dropdown.setAdapter(arrayAdapter)

            binding.dropdown.setOnItemClickListener { _, _, pos, _ ->
                val e = arrayAdapter.getItem(pos)!!
                binding.dropdown.setText(e.name, false)

                if (e.id == lastSelectedExerciseId) return@setOnItemClickListener
                lastSelectedExerciseId = e.id
                viewModel.loadExerciseData(e.id)
            }
        }
    }

    private fun showChips(){
        binding.toggleGroup.isInvisible = false
        binding.timeContainer.isInvisible = false
        binding.chart.isInvisible = false
        if (binding.toggleGroup.checkedButtonId == View.NO_ID) {
            val firstId = binding.toggleGroup.getChildAt(0).id
            binding.toggleGroup.check(firstId)
        }
    }

    private fun initalizeRecyclerView(){
        adapter = StatsAdapter(emptyList())
        binding.dataRecycler.adapter = adapter
        binding.dataRecycler.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun initializeDataFetch(){
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.records.collect { data ->
                if (data.isEmpty()) return@collect
                adapter.updateData(data)

                if(isExerciseChosen){
                    filterByPeriod(getCurrentPeriod())
                } else {
                    isExerciseChosen = true
                    showChips()
                    filterByPeriod(startPeriod)
                }
            }
        }
    }

    enum class TimePeriod(val label: String) {
        M1("1 miesiąc"),
        M3("3 miesiące"),
        M6("6 miesięcy"),
        Y1("rok"),
        Y2("dwa lata"),
        ALL("całość");

        companion object {
            fun fromLabel(label: String): TimePeriod? =
                entries.firstOrNull { it.label.equals(label, ignoreCase = true) }
        }
    }

    private fun initializeTimeDropdown(){
        binding.timeContainer.isInvisible = true;
        val timeChoiceList = TimePeriod.entries.map { it.label }
        val arrayAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, timeChoiceList)
        binding.timeDropdown.setAdapter(arrayAdapter)
        binding.timeDropdown.setOnItemClickListener { _, _, pos, _ ->
            val label = arrayAdapter.getItem(pos)!!
            val period = TimePeriod.fromLabel(label)
            filterByPeriod(period!!)
        }
        binding.timeDropdown.setText(startPeriod.label, false)
    }

    private fun getCurrentPeriod(): TimePeriod{
        return TimePeriod.fromLabel(binding.timeDropdown.text.toString())!!
    }

    private fun getCurrentChoice() : Int{
        val checkedId = binding.toggleGroup.checkedButtonId
        val view = binding.toggleGroup.findViewById<View>(checkedId)
        val tag = view?.tag as? Int
        return tag ?: 0
    }

    fun updateChart(entries: List<Entry>) {
        val ds = binding.chart.data.getDataSetByIndex(0) as LineDataSet
        ds.values = entries

        if(entries.isNotEmpty()){
            val minY = entries.minOf { it.y }
            val maxY = entries.maxOf { it.y }

            binding.chart.axisLeft.apply {
                axisMinimum = minY
                axisMaximum = maxY
                setLabelCount(6, true)
                granularity = 1f
            }

            binding.chart.xAxis.apply {
                axisMinimum = 0f
                axisMaximum = (entries.size - 1).toFloat()
            }
        }

        ds.notifyDataSetChanged()
        binding.chart.data.notifyDataChanged()
        binding.chart.notifyDataSetChanged()
        binding.chart.invalidate()
    }

    private fun renderChart(){
        val dataSet = LineDataSet(emptyList(), "Wynik").apply {
            color = ContextCompat.getColor(requireContext(), R.color.accent)
            setCircleColor(ContextCompat.getColor(requireContext(), R.color.accent))
            circleRadius = 4f
            setDrawValues(false)
            lineWidth = 3f
        }

        binding.chart.data = LineData(dataSet)
        binding.chart.invalidate()
    }

    private fun filterByPeriod(period: TimePeriod) {
        val records = viewModel.records.value
        if (records.isEmpty()) return
        val now = LocalDateTime.now()
        val startTime: LocalDateTime = when (period) {
            TimePeriod.M1 -> now.minusMonths(1)
            TimePeriod.M3 -> now.minusMonths(3)
            TimePeriod.M6 -> now.minusMonths(6)
            TimePeriod.Y1 -> now.minusYears(1)
            TimePeriod.Y2 -> now.minusYears(2)
            TimePeriod.ALL -> LocalDateTime.MIN
        }
        timeFilteredRecords.value = records.filter { r ->
            LocalDateTime.parse(r.date, dateFormatter).isAfter(startTime)
        }
    }

    private var xLabels: List<String> = emptyList()

    private fun setupChart() {
        val chart = binding.chart
        chart.isInvisible = true
        chart.description.isEnabled = false
        chart.setNoDataText("Brak danych do wyświetlenia")
        chart.setTouchEnabled(false)
        chart.isDragEnabled = false
        chart.setScaleEnabled(false)
        chart.setPinchZoom(false)
        chart.legend.isEnabled = false

        chart.axisRight.isEnabled = false
        chart.axisLeft.apply {
            setDrawAxisLine(true)
            setDrawGridLines(true)
            setDrawZeroLine(true)
        }

        chart.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            setDrawGridLines(false)

            valueFormatter = object : ValueFormatter() {
                override fun getAxisLabel(value: Float, axis: com.github.mikephil.charting.components.AxisBase?): String {
                    val i = value.toInt()
                    return xLabels.getOrNull(i) ?: ""
                }
            }

            setAvoidFirstLastClipping(true)
        }

        renderChart()
    }

    enum class Metric(val title: String, val pick: (ExerciseRecordResponse) -> Double) {
        VOLUME("Objętość", { it.volume }),
        ORM("1RM", { it.orm }),
        MAX_LOAD("Max ciężar", { it.maxLoad })
    }

    private fun metricFromChoice(choice: Int) = when (choice) {
        0 -> Metric.VOLUME
        1 -> Metric.ORM
        2 -> Metric.MAX_LOAD
        else -> Metric.VOLUME
    }

//    private fun mapToEntries(
//        records: List<ExerciseRecordResponse>,
//        choice: Int
//    ) {
//        val entries = records
//            .map {
//            r -> Entry(r.dateFloat!!, metricFromChoice(choice).pick(r).toFloat())
//        }.sortedBy { it.x }
//        points.value = entries
//    }

    private fun mapToEntries(
        records: List<ExerciseRecordResponse>,
        choice: Int
    ) {
        val sorted = records.sortedBy { it.dateParsed }

        xLabels = sorted.map { r ->
            val dt = LocalDateTime.parse(r.date, dateFormatter)
            dt.format(DateTimeFormatter.ofPattern("dd.MM"))
        }

        val metric = metricFromChoice(choice)
        val entries = sorted.mapIndexed { index, r ->
            Entry(
                index.toFloat(),
                metric.pick(r).toFloat()
            )
        }

        points.value = entries
    }


    private fun extractCurrentValue(valueId: Int, list: List<ExerciseRecordResponse>){
        when (valueId) {
            0 -> mapToEntries(list, 0)
            1 -> mapToEntries(list, 1)
            2 -> mapToEntries(list, 2)
        }
    }

    private fun initializePointsWatch() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                timeFilteredRecords.collect { list ->
                    extractCurrentValue(getCurrentChoice(), list)
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                points.collect { list ->
                    updateChart(list)
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initializeExerciseList()
        initializeMenu()
        initalizeRecyclerView()
        initializeTimeDropdown()
        setupChart()
        initializeDataFetch()
        initializePointsWatch()
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchExercises()
        isExerciseChosen = false
    }

    override fun onPause() {
        super.onPause()
        binding.dropdown.setText("", false)
        adapter.clear()
        viewModel.clearData()
    }

    fun makeToggle(text: String, tagValue: Int): MaterialButton =
        MaterialButton(
            requireContext(),
            null,
            com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            id = View.generateViewId()
            tag = tagValue
            this.text = text

            val m = (8 * resources.displayMetrics.density).roundToInt()

            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = m
                marginEnd = m
            }
        }

    private fun initializeMenu(){
        val group = binding.toggleGroup
        group.isInvisible = true
        listOf(
            makeToggle("Objętość", 0),
            makeToggle("1RM", 1),
            makeToggle("Max ciężar", 2)
        ).forEach { btn ->
            group.addView(btn)
        }
        group.isSingleSelection = true
        group.isSelectionRequired = true

        group.addOnButtonCheckedListener { g, checkedId, isChecked ->
            if (isChecked) {
                val tag = g.findViewById<View>(checkedId)?.tag as? Int
                extractCurrentValue(tag!!, timeFilteredRecords.value)
            }
        }
    }

    private class MyArrayAdapter(context: Context, @LayoutRes val itemRes: Int, list: List<Exercise>)
        : ArrayAdapter<Exercise>(context, itemRes, list){

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val v = convertView ?: LayoutInflater.from(context)
                .inflate(itemRes, parent, false)
            val tv = v.findViewById<TextView>(android.R.id.text1)
            val e = getItem(position)!!
            tv.text = e.name
            return v
        }
    }
}