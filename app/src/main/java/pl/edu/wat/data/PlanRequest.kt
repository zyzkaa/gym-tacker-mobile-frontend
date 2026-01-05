package pl.edu.wat.data

data class PlanRequest(
    val name: String,
    val description: String,
    val isPublic: Boolean,
    val days: List<DayRequest>
)
