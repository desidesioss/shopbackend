package com.example.dto

import com.example.domain.Role

data class RegisterRequest(val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)
data class AuthResponse(val token: String, val role: Role)
