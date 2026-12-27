package net.funbari.common.auth.service

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import java.lang.reflect.Proxy
import java.nio.charset.StandardCharsets
import java.time.LocalDateTime
import java.util.Date
import net.funbari.common.doma.dao.auth.AuthDao
import net.funbari.common.doma.dao.auth.AuthLoginHistoryDao
import net.funbari.common.doma.entity.auth.AuthLoginHistoryEntity
import net.funbari.common.doma.entity.auth.AuthUserEntity
import net.funbari.common.exceptions.BusinessException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthServiceTest {
    private val secret: ByteArray = "0123456789abcdef0123456789abcdef".toByteArray(StandardCharsets.UTF_8)

    private fun createSettings(): AuthSettings =
        AuthSettings({ "test-salt" }, "test-pepper", secret, "/auth/auto_login")

    private fun stubAuthDao(userById: AuthUserEntity?): AuthDao =
        Proxy.newProxyInstance(
            AuthDao::class.java.classLoader,
            arrayOf(AuthDao::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "selectByUserId", "selectLoginUserById" -> userById
                "countEmailFromUser" -> 0
                else -> null
            }
        } as AuthDao

    private fun stubHistoryDao(history: AuthLoginHistoryEntity?): AuthLoginHistoryDao =
        Proxy.newProxyInstance(
            AuthLoginHistoryDao::class.java.classLoader,
            arrayOf(AuthLoginHistoryDao::class.java),
        ) { _, method, _ ->
            if ("selectBySessionId" == method.name) history else null
        } as AuthLoginHistoryDao

    @Test
    fun getProfileClearsPasswordHashAndThrowsWhenMissing() {
        val user = AuthUserEntity()
        user.userId = 10
        user.userName = "alice"
        user.passwordHash = "secret-hash"

        val service = AuthService(createSettings(), stubAuthDao(user), stubHistoryDao(null))
        val profile = service.getProfile(10)
        assertEquals("alice", profile.userName)
        assertNull(profile.passwordHash)

        val missingService = AuthService(createSettings(), stubAuthDao(null), stubHistoryDao(null))
        assertThrows(BusinessException::class.java) { missingService.getProfile(999) }
    }

    @Test
    fun validateLoginHistoryRejectsLoggedOutOrExpiredSession() {
        val service = AuthService(createSettings(), stubAuthDao(null), stubHistoryDao(null))

        val valid = AuthLoginHistoryEntity()
        valid.loginDate = LocalDateTime.now().minusDays(1)
        service.validateLoginHistory(valid)

        val loggedOut = AuthLoginHistoryEntity()
        loggedOut.loginDate = LocalDateTime.now().minusHours(1)
        loggedOut.logoutDate = LocalDateTime.now()
        assertThrows(BusinessException::class.java) { service.validateLoginHistory(loggedOut) }

        val expired = AuthLoginHistoryEntity()
        expired.loginDate = LocalDateTime.now().minusMonths(2)
        assertThrows(BusinessException::class.java) { service.validateLoginHistory(expired) }
    }

    @Test
    fun validateTokenChecksBearerSignatureAndExpiration() {
        val user = AuthUserEntity()
        user.userId = 10
        user.userName = "alice"
        val history = AuthLoginHistoryEntity()
        history.userId = 10
        history.loginDate = LocalDateTime.now().minusMinutes(5)

        val service = AuthService(createSettings(), stubAuthDao(user), stubHistoryDao(history))

        assertFalse(service.validateToken(null).isLogin)
        assertFalse(service.validateToken("Basic abc").isLogin)
        assertFalse(service.validateToken("Bearer invalid.jwt.token").isLogin)

        val validJwt = Jwts.builder()
            .subject("10")
            .claim("sessionID", "sess-123")
            .claim("userId", 10)
            .claim("userName", "alice")
            .claim("isAdmin", true)
            .expiration(Date(System.currentTimeMillis() + 60_000L))
            .signWith(Keys.hmacShaKeyFor(secret), Jwts.SIG.HS256)
            .compact()

        val res = service.validateToken("Bearer $validJwt")
        assertNotNull(res)
        assertTrue(res.isLogin)
    }
}
