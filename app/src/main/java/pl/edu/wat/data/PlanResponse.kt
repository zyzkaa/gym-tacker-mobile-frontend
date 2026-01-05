package pl.edu.wat.data

data class PlanResponse(
    val name: String,
    val description: String,
    val isPublic: Boolean,
    val isOwner: Boolean,
    val author: UserResponse,
    val days: List<DayWithData>
) {
}