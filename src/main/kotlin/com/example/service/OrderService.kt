package com.example.service

import com.example.cache.RedisCache
import com.example.db.tables.ProductsTable
import com.example.domain.OrderItem
import com.example.domain.OrderStatus
import com.example.dto.CreateOrderRequest
import com.example.dto.OrderItemResponse
import com.example.dto.OrderResponse
import com.example.dto.StatsResponse
import com.example.queue.OrderEventPublisher
import com.example.repository.AuditLogRepository
import com.example.repository.OrderRepository
import com.example.utils.BadRequestException
import com.example.utils.Json
import com.example.utils.NotFoundException
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.math.BigDecimal
import java.util.UUID

class OrderService(
    private val orderRepository: OrderRepository = OrderRepository(),
    private val auditLogRepository: AuditLogRepository = AuditLogRepository()
) {
    fun createOrder(userId: UUID, request: CreateOrderRequest): OrderResponse {
        if (request.items.isEmpty()) throw BadRequestException("Order items cannot be empty")

        val created = transaction {
            val orderItems = request.items.map { requestItem ->
                val productRow = ProductsTable.selectAll().where { ProductsTable.id eq requestItem.productId }.singleOrNull()
                    ?: throw NotFoundException("Product ${requestItem.productId} not found")
                val stock = productRow[ProductsTable.stock]
                if (requestItem.quantity <= 0) throw BadRequestException("Quantity must be greater than 0")
                if (stock < requestItem.quantity) throw BadRequestException("Not enough stock for product ${productRow[ProductsTable.name]}")

                ProductsTable.update({ ProductsTable.id eq requestItem.productId }) {
                    it[ProductsTable.stock] = stock - requestItem.quantity
                }

                OrderItem(
                    id = UUID.randomUUID(),
                    orderId = UUID.randomUUID(),
                    productId = requestItem.productId,
                    quantity = requestItem.quantity,
                    priceAtPurchase = productRow[ProductsTable.price],
                    productName = productRow[ProductsTable.name]
                )
            }
            val total = orderItems.fold(BigDecimal.ZERO) { acc, item ->
                acc + (item.priceAtPurchase * item.quantity.toBigDecimal())
            }
            orderRepository.create(userId, orderItems, total)
        }

        auditLogRepository.log(userId.hashCode(), "ORDER_CREATED", "order", created.id.toString(), "Order created successfully")
        val response = created.toResponse()
        RedisCache.set("orders:${created.id}", Json.mapper.writeValueAsString(response))
        OrderEventPublisher.publish("{\"event\":\"ORDER_CREATED\",\"orderId\":\"${created.id}\",\"userId\":\"$userId\"}")
        return response
    }

    fun getUserOrders(userId: UUID): List<OrderResponse> =
        orderRepository.findAllByUser(userId).map { it.toResponse() }

    fun cancelOrder(orderId: UUID, userId: UUID) {
        val order = orderRepository.findByIdForUser(orderId, userId) ?: throw NotFoundException("Order not found")
        if (order.status == OrderStatus.CANCELLED) throw BadRequestException("Order already cancelled")

        transaction {
            order.items.forEach { item ->
                val row = ProductsTable.selectAll().where { ProductsTable.id eq item.productId }.single()
                ProductsTable.update({ ProductsTable.id eq item.productId }) {
                    it[ProductsTable.stock] = row[ProductsTable.stock] + item.quantity
                }
            }
            orderRepository.cancel(orderId, userId)
        }

        auditLogRepository.log(userId.hashCode(), "ORDER_CANCELLED", "order", orderId.toString(), "Order cancelled")
        RedisCache.delete("orders:$orderId")
        OrderEventPublisher.publish("{\"event\":\"ORDER_CANCELLED\",\"orderId\":\"$orderId\",\"userId\":\"$userId\"}")
    }

    fun stats(): StatsResponse {
        val stats = orderRepository.stats()
        return StatsResponse(stats.totalOrders, stats.cancelledOrders, stats.revenue)
    }

    private fun com.example.domain.Order.toResponse() = OrderResponse(
        id = id,
        status = status,
        totalAmount = totalAmount,
        createdAt = createdAt,
        items = items.map {
            OrderItemResponse(
                productId = it.productId,
                productName = it.productName ?: "Unknown",
                quantity = it.quantity,
                priceAtPurchase = it.priceAtPurchase
            )
        }
    )
}
