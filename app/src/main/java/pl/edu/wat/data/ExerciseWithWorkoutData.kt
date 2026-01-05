package pl.edu.wat.data

data class ExerciseWithWorkoutData(
    val exercise: Exercise,
    val order: Int,
    val sets: MutableList<WorkoutSet>
)
