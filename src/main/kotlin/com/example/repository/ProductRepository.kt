package com.example.repository

import com.example.db.tables.ProductsTable
import com.example.domain.Product
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import org.jetbrains.exposed.sql.deleteWhere
import java.math.BigDecimal
import java.util.UUID
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq

class ProductRepository {
    fun findAll(): List<Product> = transaction {
        ProductsTable.selectAll().orderBy(ProductsTable.createdAt to SortOrder.DESC).map { it.toProduct() }
    }

    fun findById(id: UUID): Product? = transaction {
        ProductsTable.selectAll().where { ProductsTable.id eq id }.singleOrNull()?.toProduct()
    }

    fun create(name: String, description: String, price: BigDecimal, stock: Int): Product = transaction {
        val id = UUID.randomUUID()
        val now = java.time.LocalDateTime.now()
        ProductsTable.insert {
            it[ProductsTable.id] = id
            it[ProductsTable.name] = name
            it[ProductsTable.description] = description
            it[ProductsTable.price] = price
            it[ProductsTable.stock] = stock
            it[ProductsTable.createdAt] = now
        }
        Product(id, name, description, price, stock, now)
    }

    fun update(id: UUID, name: String, description: String, price: BigDecimal, stock: Int): Boolean = transaction {
        ProductsTable.update({ ProductsTable.id eq id }) {
            it[ProductsTable.name] = name
            it[ProductsTable.description] = description
            it[ProductsTable.price] = price
            it[ProductsTable.stock] = stock
        } > 0
    }

    fun delete(id: UUID): Boolean = transaction {
        ProductsTable.deleteWhere { ProductsTable.id eq id } > 0
    }

    private fun ResultRow.toProduct() = Product(
        id = this[ProductsTable.id],
        name = this[ProductsTable.name],
        description = this[ProductsTable.description],
        price = this[ProductsTable.price],
        stock = this[ProductsTable.stock],
        createdAt = this[ProductsTable.createdAt]
    )
}
