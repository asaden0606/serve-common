package net.funbari.common.auth.model

@JvmRecord
data class LoginRequest(val email: String?, val password: String?)
