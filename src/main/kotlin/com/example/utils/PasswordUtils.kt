package com.example.utils

import org.mindrot.jbcrypt.BCrypt

object PasswordUtils {
    fun hash(value: String): String = BCrypt.hashpw(value, BCrypt.gensalt())
    fun verify(plain: String, hash: String): Boolean = BCrypt.checkpw(plain, hash)
}
