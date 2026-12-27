package net.funbari.common.auth.model

import java.time.LocalDateTime
import net.funbari.common.doma.entity.auth.AuthUserEntity

open class LoginResponse {
    open var users: AuthUserEntity? = null
    open var expireDate: LocalDateTime? = null
    open var token: String? = null
}
