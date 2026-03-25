package com.example.config

object AppConfig {
    val serverPort: Int = System.getenv("PORT")?.toIntOrNull() ?: 8080

    val jdbcUrl: String = System.getenv("JDBC_URL") ?: "jdbc:postgresql://localhost:5432/shopdb"
    val jdbcUser: String = System.getenv("DB_USER") ?: "shop"
    val jdbcPassword: String = System.getenv("DB_PASSWORD") ?: "shop"

    val jwtSecret: String = System.getenv("JWT_SECRET") ?: "super-secret-jwt-key-for-dev"
    val jwtIssuer: String = System.getenv("JWT_ISSUER") ?: "ktor-shop"
    val jwtAudience: String = System.getenv("JWT_AUDIENCE") ?: "ktor-shop-users"
    val jwtRealm: String = System.getenv("JWT_REALM") ?: "shop-app"
    val jwtExpiresMs: Long = System.getenv("JWT_EXPIRES_MS")?.toLongOrNull() ?: 86_400_000

    val redisHost: String = System.getenv("REDIS_HOST") ?: "localhost"
    val redisPort: Int = System.getenv("REDIS_PORT")?.toIntOrNull() ?: 6379
    val redisPassword: String? = System.getenv("REDIS_PASSWORD")
    val redisTtlSeconds: Long = System.getenv("REDIS_TTL_SECONDS")?.toLongOrNull() ?: 120L

    val rabbitHost: String = System.getenv("RABBITMQ_HOST") ?: "localhost"
    val rabbitPort: Int = System.getenv("RABBITMQ_PORT")?.toIntOrNull() ?: 5672
    val rabbitUser: String = System.getenv("RABBITMQ_USER") ?: "guest"
    val rabbitPassword: String = System.getenv("RABBITMQ_PASSWORD") ?: "guest"
    const val orderQueue = "order.events"

    val adminEmail: String = System.getenv("ADMIN_EMAIL") ?: "admin@example.com"
    val adminPassword: String = System.getenv("ADMIN_PASSWORD") ?: "admin123"
}
