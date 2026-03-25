package com.example.dto

import com.example.domain.OrderStatus
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class CreateOrderItemRequest(val productId: UUID, val quantity: Int)
data class CreateOrderRequest(val items: List<CreateOrderItemRequest>)

data class OrderItemResponse(
    val productId: UUID,
    val productName: String,
    val quantity: Int,
    val priceAtPurchase: BigDecimal
)

data class OrderResponse(
    val id: UUID,
    val status: OrderStatus,
    val totalAmount: BigDecimal,
    val createdAt: LocalDateTime,
    val items: List<OrderItemResponse>
)

data class StatsResponse(
    val totalOrders: Long,
    val cancelledOrders: Long,
    val revenue: BigDecimal
)
