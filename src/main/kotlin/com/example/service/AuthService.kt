package com.example.service

import com.example.domain.Role
import com.example.dto.AuthResponse
import com.example.repository.UserRepository
import com.example.utils.BadRequestException
import com.example.utils.JwtUtils
import com.example.utils.PasswordUtils
import com.example.utils.UnauthorizedException

class AuthService(
    private val userRepository: UserRepository = UserRepository()
) {
    fun register(email: String, password: String): AuthResponse {
        if (email.isBlank() || password.length < 4) throw BadRequestException("Invalid email or password")
        if (userRepository.findByEmail(email) != null) throw BadRequestException("User already exists")
        val user = userRepository.create(email, PasswordUtils.hash(password), Role.USER)
        return AuthResponse(JwtUtils.generateToken(user.id, user.role), user.role)
    }

    fun login(email: String, password: String): AuthResponse {
        val user = userRepository.findByEmail(email) ?: throw UnauthorizedException("Invalid credentials")
        if (!PasswordUtils.verify(password, user.passwordHash)) throw UnauthorizedException("Invalid credentials")
        return AuthResponse(JwtUtils.generateToken(user.id, user.role), user.role)
    }
}
