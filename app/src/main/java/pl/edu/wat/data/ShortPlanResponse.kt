package pl.edu.wat.data

data class ShortPlanResponse (
    val id: Int,
    val name: String,
    val days: List<DayItem>
){
    data class DayItem(
        val weekdayId: Int?,
        val name: String,
        val dayId: Int
    )
}

