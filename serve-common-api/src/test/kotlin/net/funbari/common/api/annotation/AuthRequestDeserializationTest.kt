package net.funbari.common.api.annotation

import net.funbari.common.auth.model.DeleteUserRequest
import net.funbari.common.auth.model.EditPasswordRequest
import net.funbari.common.auth.model.EditUserRequest
import net.funbari.common.auth.model.HasSessionResponse
import net.funbari.common.auth.model.LoginRequest
import net.funbari.common.auth.model.ResetPasswordRequest
import net.funbari.common.auth.model.SignupRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRequestDeserializationTest {

    private val mapper = ObjectMapperContextResolver().getContext(null)

    @Test
    fun deserializeLoginRequest() {
        val req = mapper.readValue(
            """{"email":"user@example.com","password":"secret"}""",
            LoginRequest::class.java
        )
        assertEquals("user@example.com", req.email)
        assertEquals("secret", req.password)
    }

    @Test
    fun deserializeSignupRequest() {
        val req = mapper.readValue(
            """{"key":"k1","password":"pw","userName":"alice"}""",
            SignupRequest::class.java
        )
        assertEquals("k1", req.key)
        assertEquals("pw", req.password)
        assertEquals("alice", req.userName)
    }

    @Test
    fun deserializeResetPasswordRequest() {
        val req = mapper.readValue(
            """{"key":"rk","password":"newpw"}""",
            ResetPasswordRequest::class.java
        )
        assertEquals("rk", req.key)
        assertEquals("newpw", req.password)
    }

    @Test
    fun deserializeEditUserRequest() {
        val req = mapper.readValue(
            """{"userId":7,"userName":"bob","email":"bob@example.com","isAdmin":true}""",
            EditUserRequest::class.java
        )
        assertEquals(7, req.userId)
        assertEquals("bob", req.userName)
        assertEquals("bob@example.com", req.email)
        assertTrue(req.isAdmin)
    }

    @Test
    fun deserializeEditPasswordRequest() {
        val req = mapper.readValue(
            """{"userId":7,"password":"npw"}""",
            EditPasswordRequest::class.java
        )
        assertEquals(7, req.userId)
        assertEquals("npw", req.password)
    }

    @Test
    fun deserializeDeleteUserRequest() {
        val req = mapper.readValue(
            """{"deletedUserId":42}""",
            DeleteUserRequest::class.java
        )
        assertEquals(42, req.deletedUserId)
    }

    @Test
    fun serializeHasSessionResponseUsesJavaBeansLoginProperty() {
        val resp = HasSessionResponse().apply { isLogin = true }
        val json = mapper.writeValueAsString(resp)
        assertTrue("Expected JavaBeans 'login' property in JSON: $json", json.contains(""""login":true"""))
    }
}
