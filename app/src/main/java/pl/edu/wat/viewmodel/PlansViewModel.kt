package pl.edu.wat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import pl.edu.wat.data.ShortPlanResponse
import pl.edu.wat.network.RetrofitClient

class PlansViewModel : ViewModel() {
    private val api = RetrofitClient.api

    private val _plans = MutableStateFlow<List<ShortPlanResponse>>(emptyList())
    val plans: StateFlow<List<ShortPlanResponse>> = _plans

    fun fetchPlans() {
        viewModelScope.launch {
            val fetchedPlans = api.getMyPlans()
            _plans.value = fetchedPlans
        }
    }

    fun subtitleFor(plan: ShortPlanResponse): String {
        val dayNames = plan.days
            .sortedWith(compareBy(nullsLast(naturalOrder<Int>())) { it.weekdayId })
            .map { it.name }
        return dayNames.joinToString(", ")
    }
}