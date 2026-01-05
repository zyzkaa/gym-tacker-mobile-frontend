package pl.edu.wat.data

data class SearchExercisesRequest(
    val search: String,
    val muscleIds: List<Int>
) {
}