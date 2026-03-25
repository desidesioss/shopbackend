package com.example.domain

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

enum class Role { USER, ADMIN }
enum class OrderStatus { CREATED, CANCELLED }

data class User(
    val id: UUID,
    val email: String,
    val passwordHash: String,
    val role: Role
)

data class Product(
    val id: UUID,
    val name: String,
    val description: String,
    val price: BigDecimal,
    val stock: Int,
    val createdAt: LocalDateTime
)

data class Order(
    val id: UUID,
    val userId: UUID,
    val status: OrderStatus,
    val totalAmount: BigDecimal,
    val createdAt: LocalDateTime,
    val items: List<OrderItem>
)

data class OrderItem(
    val id: UUID,
    val orderId: UUID,
    val productId: UUID,
    val quantity: Int,
    val priceAtPurchase: BigDecimal,
    val productName: String? = null
)
