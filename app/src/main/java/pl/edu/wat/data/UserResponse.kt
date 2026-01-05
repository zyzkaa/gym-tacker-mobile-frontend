package pl.edu.wat.data

data class UserResponse(
    val id: String,
    val username: String,
    val email: String,
    val isAdmin: Boolean
)
