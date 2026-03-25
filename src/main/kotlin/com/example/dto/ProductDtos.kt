package com.example.dto

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class ProductCreateRequest(
    val name: String,
    val description: String,
    val price: BigDecimal,
    val stock: Int
)

data class ProductUpdateRequest(
    val name: String,
    val description: String,
    val price: BigDecimal,
    val stock: Int
)

data class ProductResponse(
    val id: UUID,
    val name: String,
    val description: String,
    val price: BigDecimal,
    val stock: Int,
    val createdAt: LocalDateTime
)
