package net.funbari.common.auth.model

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty

data class SignupRequest @JsonCreator constructor(
    @param:JsonProperty("key") val key: String?,
    @param:JsonProperty("password") val password: String?,
    @param:JsonProperty("userName") val userName: String?
)
