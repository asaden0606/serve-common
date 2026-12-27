package net.funbari.common.api.service

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import jakarta.servlet.http.HttpServletRequest
import net.funbari.common.auth.service.AuthService
import net.funbari.common.auth.service.AuthSettings
import net.funbari.common.doma.dao.auth.AuthDao
import net.funbari.common.doma.dao.auth.AuthLoginHistoryDao
import net.funbari.common.doma.entity.auth.AuthLoginHistoryEntity
import net.funbari.common.doma.entity.auth.AuthUserEntity
import net.funbari.common.exceptions.BusinessException
import org.glassfish.jersey.media.multipart.FormDataContentDisposition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.lang.reflect.Proxy
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.util.Date

class ServletServiceTest {

    companion object {
        private val SECRET = "0123456789abcdef0123456789abcdef".toByteArray(StandardCharsets.UTF_8)

        private fun createServletService(sessionUser: AuthUserEntity?): ServletService {
            val settings = AuthSettings({ "salt" }, "pepper", SECRET, "/auth/auto_login")
            val authDao = Proxy.newProxyInstance(
                AuthDao::class.java.classLoader,
                arrayOf<Class<*>>(AuthDao::class.java)
            ) { _, m, _ -> if ("selectLoginUserById" == m.name) sessionUser else null } as AuthDao
            val history = AuthLoginHistoryEntity()
            history.userId = sessionUser?.userId ?: 0
            val historyDao = Proxy.newProxyInstance(
                AuthLoginHistoryDao::class.java.classLoader,
                arrayOf<Class<*>>(AuthLoginHistoryDao::class.java)
            ) { _, m, _ -> if ("selectBySessionId" == m.name) (if (sessionUser != null) history else null) else null } as AuthLoginHistoryDao
            return ServletService(AuthService(settings, authDao, historyDao), SECRET, "http://localhost:3001")
        }

        private fun stubRequestWithSession(sessionId: String?): HttpServletRequest {
            val jwt = if (sessionId == null) null else Jwts.builder()
                .claim("sessionID", sessionId)
                .expiration(Date(System.currentTimeMillis() + 60_000L))
                .signWith(Keys.hmacShaKeyFor(SECRET), Jwts.SIG.HS256)
                .compact()
            return Proxy.newProxyInstance(
                HttpServletRequest::class.java.classLoader,
                arrayOf<Class<*>>(HttpServletRequest::class.java)
            ) { _, method, args ->
                if ("getHeader" == method.name && args != null && args.size == 1) {
                    val headerName = args[0] as String
                    if ("Authorization".equals(headerName, ignoreCase = true) && jwt != null) {
                        return@newProxyInstance "Bearer $jwt"
                    }
                }
                null
            } as HttpServletRequest
        }
    }

    @Test
    fun createOutPathRejectsUnsafeOrMissingExtensions() {
        val service = createServletService(null)

        val okDetail = FormDataContentDisposition.name("file").fileName("../../test.PNG").build()
        val path = service.createOutPath(okDetail)
        assertTrue(path.endsWith(".png"))
        assertFalse(path.contains(".."))

        val noExt = FormDataContentDisposition.name("file").fileName("README").build()
        assertThrows(BusinessException::class.java) { service.createOutPath(noExt) }

        val badExt = FormDataContentDisposition.name("file").fileName("malware.exe").build()
        assertThrows(BusinessException::class.java) { service.createOutPath(badExt) }
    }

    @Test
    fun writeStreamFileSavesValidFileAndRejectsOverMaxSize() {
        val service = createServletService(null)
        val tempDir = Files.createTempDirectory("serve-common-upload-test")
        try {
            val detail = FormDataContentDisposition.name("file").fileName("sample.txt").build()
            val savedRelPath = service.writeStreamFile(
                tempDir.toString(),
                ByteArrayInputStream("hello".toByteArray(StandardCharsets.UTF_8)),
                detail
            )
            assertNotNull(savedRelPath)
            assertTrue(Files.exists(tempDir.resolve("uploads").resolve(savedRelPath!!)))
            assertTrue(service.deleteFile(tempDir.toString(), savedRelPath))

            val oversized = ByteArray(ServletService.MAX_FILE_SIZE.toInt() + 1)
            assertThrows(BusinessException::class.java) {
                service.writeStreamFile(
                    tempDir.toString(),
                    ByteArrayInputStream(oversized),
                    detail
                )
            }
        } finally {
            Files.walk(tempDir)
                .sorted { a, b -> b.compareTo(a) }
                .forEach { p -> p.toFile().delete() }
        }
    }

    @Test
    fun requireOwnerOrAdminEnforcesOwnershipAndAdminPrivilege() {
        val owner = AuthUserEntity()
        owner.userId = 100
        owner.isAdmin = false
        val ownerService = createServletService(owner)
        val req = stubRequestWithSession("sess-1")

        assertEquals(Integer.valueOf(100), ownerService.requireOwnerOrAdmin(req, 100, "NG").userId)
        assertThrows(BusinessException::class.java) { ownerService.requireOwnerOrAdmin(req, 200, "NG") }

        val admin = AuthUserEntity()
        admin.userId = 1
        admin.isAdmin = true
        val adminService = createServletService(admin)
        assertEquals(Integer.valueOf(1), adminService.requireOwnerOrAdmin(req, 200, "NG").userId)
    }
}
