package pl.edu.wat.data

import java.time.LocalDateTime

data class WorkoutRequest(
    val date: String,
    val dayId: Int?,
    val exercises: List<Exercise>
) {
    data class Exercise(
        val id: Int,
        val order: Int,
        val sets: List<Set>
    )
    data class Set(
        val order: Int,
        val reps: Int,
        val weight: Double
    )

}
