package net.funbari.common.auth.model

@JvmRecord
data class ResetPasswordRequest(val key: String?, val password: String?)
