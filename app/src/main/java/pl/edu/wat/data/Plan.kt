package pl.edu.wat.data

data class Plan(
    val name: String,
    val desc: String,
    val isPublic: Boolean,
    val days: List<DayWithData>
)
