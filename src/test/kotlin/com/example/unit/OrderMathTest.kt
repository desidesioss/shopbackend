package com.example.unit

import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals

class OrderMathTest {
    @Test
    fun `total should be calculated correctly`() {
        val total = (BigDecimal("10.00") * BigDecimal("2")) + (BigDecimal("5.50") * BigDecimal("1"))
        assertEquals(BigDecimal("25.50"), total)
    }
}
