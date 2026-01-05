package pl.edu.wat.data

data class DayRequest(
    var name: String,
    var weekday: Int?,
    val exercises: List<DayExerciseRequest>
) {
}