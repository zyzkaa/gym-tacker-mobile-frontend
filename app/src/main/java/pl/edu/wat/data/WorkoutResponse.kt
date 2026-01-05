package pl.edu.wat.data

import java.time.LocalDateTime

data class WorkoutResponse(
    val id: Int,
    val date: String,
    val dayName: String?,
    val planName: String?,
    val exercises: List<Exercise>
) {
    data class Exercise(
        val exercise: pl.edu.wat.data.Exercise,
        val sets: List<Set>,
        val order: Int
    )

    data class Set(
        val setNumber: Int,
        val repetitions: Int,
        val weight: Double
    )
}
