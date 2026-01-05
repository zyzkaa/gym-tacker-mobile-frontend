package pl.edu.wat.data

data class DayExerciseRequest(
    val exerciseId: Int,
    var sets: Int,
    var reps: Int,
    var order: Int
)
