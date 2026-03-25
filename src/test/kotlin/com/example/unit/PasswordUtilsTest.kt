package com.example.unit

import com.example.utils.PasswordUtils
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PasswordUtilsTest {
    @Test
    fun `hash should verify correct password`() {
        val hash = PasswordUtils.hash("secret")
        assertTrue(PasswordUtils.verify("secret", hash))
    }

    @Test
    fun `hash should reject wrong password`() {
        val hash = PasswordUtils.hash("secret")
        assertFalse(PasswordUtils.verify("other", hash))
    }
}
