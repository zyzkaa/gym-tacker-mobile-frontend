package pl.edu.wat.data

data class WorkoutsPaginationResponse(
    val workouts: List<ShortWorkoutResponse>,
    val totalPages: Int
)
