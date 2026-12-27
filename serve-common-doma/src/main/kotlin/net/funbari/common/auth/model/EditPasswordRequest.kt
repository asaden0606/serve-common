package net.funbari.common.auth.model

@JvmRecord
data class EditPasswordRequest(val userId: Int, val password: String?)
