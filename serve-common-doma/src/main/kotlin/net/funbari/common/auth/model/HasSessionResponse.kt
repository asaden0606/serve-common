package net.funbari.common.auth.model

import java.time.LocalDateTime

open class HasSessionResponse {
    open var expireDate: LocalDateTime? = null
    open var isLogin: Boolean = false
}
