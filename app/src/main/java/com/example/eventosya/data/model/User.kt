package com.example.eventosya.data.model

data class User(
    val id: String = "",
    val email: String = "",
    val role: UserRole = UserRole.USER
)

enum class UserRole {
    ADMIN, STAFF, USER
}
