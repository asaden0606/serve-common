package net.funbari.common.auth.model

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty

data class LoginRequest @JsonCreator constructor(
    @param:JsonProperty("email") val email: String?,
    @param:JsonProperty("password") val password: String?
)
