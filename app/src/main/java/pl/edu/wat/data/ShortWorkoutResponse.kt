package pl.edu.wat.data

data class ShortWorkoutResponse(
    val id: Int,
    val dayName: String,
    val date: String,
    val planName: String?,
    val exercises: List<String>
)
