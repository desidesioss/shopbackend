package com.example.cache

import com.example.config.AppConfig
import redis.clients.jedis.DefaultJedisClientConfig
import redis.clients.jedis.HostAndPort
import redis.clients.jedis.JedisPooled

object RedisCache {
    private lateinit var client: JedisPooled

    fun init() {
        val config = DefaultJedisClientConfig.builder()
            .password(AppConfig.redisPassword)
            .build()
        client = JedisPooled(HostAndPort(AppConfig.redisHost, AppConfig.redisPort), config)
    }

    fun get(key: String): String? = runCatching { client.get(key) }.getOrNull()

    fun set(key: String, value: String) {
        runCatching { client.setex(key, AppConfig.redisTtlSeconds, value) }
    }

    fun delete(vararg keys: String) {
        if (keys.isNotEmpty()) runCatching { client.del(*keys) }
    }

    fun close() {
        if (::client.isInitialized) client.close()
    }
}
