package pl.edu.wat.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import pl.edu.wat.data.Exercise
import pl.edu.wat.data.ExerciseRecordResponse
import pl.edu.wat.network.RetrofitClient
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class StatsViewModel : ViewModel() {
    private val api = RetrofitClient.api
//    private var cache: List<Exercise>? = null
    private val _exercises = MutableLiveData<List<Exercise>>()
    val exercises: LiveData<List<Exercise>> = _exercises
    private val _records = MutableStateFlow<List<ExerciseRecordResponse>>(emptyList())
    val records: StateFlow<List<ExerciseRecordResponse>> = _records

    fun fetchExercises() {
        viewModelScope.launch {
            _exercises.value = api.getRecordedExercises().sortedBy { it.name }
            _exercises.value.forEach { e ->
                Log.e("exercise", e.name)
            }
        }
    }

    fun loadExerciseData(id: Int) = viewModelScope.launch(Dispatchers.IO) {
        val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
        val zone = ZoneId.systemDefault()
        runCatching { api.getExerciseRecords(id) }
            .onSuccess {
                it.forEach { r ->
                    r.dateParsed = LocalDateTime.parse(r.date, dateFormatter)
                    r.dateFloat = r.dateParsed!!.atZone(zone).toInstant().toEpochMilli().toFloat()
                }
                _records.value = it.sortedByDescending { e -> e.date}
            }
            .onFailure { }
    }

    fun clearData(){
        _records.value = emptyList()
    }
}