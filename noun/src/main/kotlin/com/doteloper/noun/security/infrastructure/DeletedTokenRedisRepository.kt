package com.doteloper.noun.security.infrastructure

import com.doteloper.noun.security.domain.repository.DeletedTokenRepository
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit

@Component
class DeletedTokenRedisRepository(
    private val redisTemplate: StringRedisTemplate,
) : DeletedTokenRepository {

    override fun save(deletedToken: String) {
        redisTemplate.opsForValue()
            .set(deletedToken, ACCESS_TOKEN, 30, TimeUnit.MINUTES)
    }

    override fun find(deletedToken: String): String? {
        return redisTemplate.opsForValue()
            .get(deletedToken)
    }

    companion object {
        private const val ACCESS_TOKEN = "access_token"
    }
}