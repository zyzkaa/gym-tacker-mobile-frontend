package pl.edu.wat.data

data class RegisterRequest(
    val email: String,
    val username: String,
    val password: String,
    val isAdmin: Boolean
)
