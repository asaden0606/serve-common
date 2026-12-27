package net.funbari.common.auth.model

@JvmRecord
data class SignupRequest(val key: String?, val password: String?, val userName: String?)
