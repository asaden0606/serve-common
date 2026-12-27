package net.funbari.common.auth.model

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty

data class DeleteUserRequest @JsonCreator constructor(
    @param:JsonProperty("deletedUserId") val deletedUserId: Int
)
