package net.funbari.common.auth.model

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty

data class EditUserRequest @JsonCreator constructor(
    @param:JsonProperty("userId") val userId: Int,
    @param:JsonProperty("userName") val userName: String?,
    @param:JsonProperty("email") val email: String?,
    @param:JsonProperty("isAdmin") @get:JsonProperty("isAdmin") val isAdmin: Boolean
)
