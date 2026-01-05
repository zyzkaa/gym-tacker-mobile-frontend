package pl.edu.wat.data

import java.time.LocalDateTime

data class ExerciseRecordResponse(
    val date: String,
    var dateParsed : LocalDateTime?,
    var dateFloat : Float?,
    val volume: Double,
    val orm: Double,
    val maxLoad: Double,
    val sets: List<Set>
) {
    data class Set(
        val number: Int,
        val reps: Int,
        val weight: Double
    )
}
