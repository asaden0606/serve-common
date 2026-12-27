package net.funbari.common.auth.model

@JvmRecord
data class EditUserRequest(val userId: Int, val userName: String?, val email: String?, val isAdmin: Boolean)
