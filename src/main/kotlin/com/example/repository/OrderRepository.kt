package com.example.repository

import com.example.db.tables.OrderItemsTable
import com.example.db.tables.OrdersTable
import com.example.db.tables.ProductsTable
import com.example.domain.Order
import com.example.domain.OrderItem
import com.example.domain.OrderStatus
import org.jetbrains.exposed.sql.JoinType
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

class OrderRepository {
    data class OrderStats(val totalOrders: Long, val cancelledOrders: Long, val revenue: BigDecimal)

    fun create(userId: UUID, items: List<OrderItem>, totalAmount: BigDecimal): Order = transaction {
        val orderId = UUID.randomUUID()
        val now = LocalDateTime.now()
        OrdersTable.insert {
            it[OrdersTable.id] = orderId
            it[OrdersTable.userId] = userId
            it[OrdersTable.status] = OrderStatus.CREATED.name
            it[OrdersTable.totalAmount] = totalAmount
            it[OrdersTable.createdAt] = now
        }
        items.forEach { item ->
            OrderItemsTable.insert {
                it[OrderItemsTable.id] = item.id
                it[OrderItemsTable.orderId] = orderId
                it[OrderItemsTable.productId] = item.productId
                it[OrderItemsTable.quantity] = item.quantity
                it[OrderItemsTable.priceAtPurchase] = item.priceAtPurchase
            }
        }
        Order(orderId, userId, OrderStatus.CREATED, totalAmount, now, items.map { it.copy(orderId = orderId) })
    }

    fun findAllByUser(userId: UUID): List<Order> = transaction {
        val rows = OrdersTable.selectAll().where { OrdersTable.userId eq userId }.toList()
        rows.map { row -> row.toOrder(loadItems(row[OrdersTable.id])) }
    }

    fun findByIdForUser(orderId: UUID, userId: UUID): Order? = transaction {
        OrdersTable.selectAll().where { (OrdersTable.id eq orderId) and (OrdersTable.userId eq userId) }
            .singleOrNull()
            ?.let { it.toOrder(loadItems(orderId)) }
    }

    fun cancel(orderId: UUID, userId: UUID): Boolean = transaction {
        OrdersTable.update({ (OrdersTable.id eq orderId) and (OrdersTable.userId eq userId) }) {
            it[OrdersTable.status] = OrderStatus.CANCELLED.name
        } > 0
    }

    fun stats(): OrderStats = transaction {
        val total = OrdersTable.selectAll().count()
        val cancelled = OrdersTable.selectAll().where { OrdersTable.status eq OrderStatus.CANCELLED.name }.count()
        val revenue = OrdersTable.selectAll()
            .where { OrdersTable.status eq OrderStatus.CREATED.name }
            .sumOf { it[OrdersTable.totalAmount] }
        OrderStats(total, cancelled, revenue)
    }

    private fun loadItems(orderId: UUID): List<OrderItem> {
        return OrderItemsTable
            .join(ProductsTable, JoinType.INNER, OrderItemsTable.productId, ProductsTable.id)
            .selectAll().where { OrderItemsTable.orderId eq orderId }
            .map {
                OrderItem(
                    id = it[OrderItemsTable.id],
                    orderId = it[OrderItemsTable.orderId],
                    productId = it[OrderItemsTable.productId],
                    quantity = it[OrderItemsTable.quantity],
                    priceAtPurchase = it[OrderItemsTable.priceAtPurchase],
                    productName = it[ProductsTable.name]
                )
            }
    }

    private fun ResultRow.toOrder(items: List<OrderItem>) = Order(
        id = this[OrdersTable.id],
        userId = this[OrdersTable.userId],
        status = OrderStatus.valueOf(this[OrdersTable.status]),
        totalAmount = this[OrdersTable.totalAmount],
        createdAt = this[OrdersTable.createdAt],
        items = items
    )
}
