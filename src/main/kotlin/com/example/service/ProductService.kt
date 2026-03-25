package com.example.service

import com.example.cache.RedisCache
import com.example.domain.Product
import com.example.dto.ProductCreateRequest
import com.example.dto.ProductResponse
import com.example.dto.ProductUpdateRequest
import com.example.repository.ProductRepository
import com.example.utils.Json
import com.example.utils.NotFoundException
import java.util.UUID

class ProductService(
    private val productRepository: ProductRepository = ProductRepository()
) {
    private val allKey = "products:all"

    fun getAll(): List<ProductResponse> {
        RedisCache.get(allKey)?.let {
            return Json.mapper.readValue(it, Json.mapper.typeFactory.constructCollectionType(List::class.java, ProductResponse::class.java))
        }
        val data = productRepository.findAll().map { it.toResponse() }
        RedisCache.set(allKey, Json.mapper.writeValueAsString(data))
        return data
    }

    fun getById(id: UUID): ProductResponse {
        val key = "products:$id"
        RedisCache.get(key)?.let { return Json.mapper.readValue(it, ProductResponse::class.java) }
        val product = productRepository.findById(id)?.toResponse() ?: throw NotFoundException("Product not found")
        RedisCache.set(key, Json.mapper.writeValueAsString(product))
        return product
    }

    fun create(request: ProductCreateRequest): ProductResponse {
        val product = productRepository.create(request.name, request.description, request.price, request.stock).toResponse()
        invalidate(product.id)
        return product
    }

    fun update(id: UUID, request: ProductUpdateRequest): ProductResponse {
        if (!productRepository.update(id, request.name, request.description, request.price, request.stock)) {
            throw NotFoundException("Product not found")
        }
        invalidate(id)
        return getById(id)
    }

    fun delete(id: UUID) {
        if (!productRepository.delete(id)) throw NotFoundException("Product not found")
        invalidate(id)
    }

    private fun invalidate(id: UUID) {
        RedisCache.delete(allKey, "products:$id")
    }

    private fun Product.toResponse() = ProductResponse(id, name, description, price, stock, createdAt)
}
