package pl.edu.wat.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.forEach
import kotlinx.coroutines.launch
import pl.edu.wat.data.DayWithData
import pl.edu.wat.data.Plan
import pl.edu.wat.mapper.toRequest
import pl.edu.wat.network.RetrofitClient

class PlanCreatorViewModel : ViewModel() {
    private val api = RetrofitClient.api
    private val _days = MutableStateFlow<List<DayWithData>>(emptyList())
    val days: StateFlow<List<DayWithData>> = _days
    private val _events = MutableSharedFlow<Event>()
    val events: SharedFlow<Event> = _events

    enum class ValidationError { EMPTY_NAME, EMPTY_DAYS }

    fun validate(name: String): ValidationError? = when {
        name.isBlank() -> ValidationError.EMPTY_NAME
        days.value.isEmpty() -> ValidationError.EMPTY_DAYS
        else -> null
    }

    fun addDay(day: DayWithData){
        _days.value += day
    }

    fun removeAt(idx: Int){
        _days.value = _days.value.toMutableList().apply { removeAt(idx) }
    }

    sealed class Event {
        data class GoToDetails(val idx: Int) : Event()
        data class ShowError(val message: String?) : Event()
    }

    fun savePlan(name: String, desc: String, isPublic: Boolean){
        val planData = Plan(
            name,
            desc,
            isPublic,
            _days.value
        )

        viewModelScope.launch {
            runCatching { api.addPlan(planData.toRequest()) }
                .onSuccess { id -> _events.emit(Event.GoToDetails(id)) }
                .onFailure { e -> _events.emit(Event.ShowError(e.message)) }

        }
    }
}