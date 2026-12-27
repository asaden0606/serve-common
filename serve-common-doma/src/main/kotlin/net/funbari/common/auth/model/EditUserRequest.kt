package net.funbari.common.auth.model

data class EditUserRequest(val userId: Int, val userName: String?, val email: String?, val isAdmin: Boolean)
