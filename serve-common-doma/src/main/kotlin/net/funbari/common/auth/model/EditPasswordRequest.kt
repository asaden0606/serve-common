package net.funbari.common.auth.model

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty

data class EditPasswordRequest @JsonCreator constructor(
    @param:JsonProperty("userId") val userId: Int,
    @param:JsonProperty("password") val password: String?
)
