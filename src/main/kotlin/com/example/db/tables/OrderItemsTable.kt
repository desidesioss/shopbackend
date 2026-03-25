package com.example.db.tables

import org.jetbrains.exposed.sql.Table

object OrderItemsTable : Table("order_items") {
    val id = uuid("id")
    val orderId = uuid("order_id").references(OrdersTable.id).index()
    val productId = uuid("product_id").references(ProductsTable.id).index()
    val quantity = integer("quantity")
    val priceAtPurchase = decimal("price_at_purchase", 10, 2)
    override val primaryKey = PrimaryKey(id)
}
