package net.funbari.common.auth.service

import java.util.function.Supplier

open class AuthSettings(
    private val saltSupplier: Supplier<String>,
    pepper: String?,
    open val tokenSecretBytes: ByteArray,
    autoLoginPath: String?,
) {
    open val pepper: String = pepper ?: ""
    open val autoLoginPath: String = autoLoginPath ?: "/auth/auto_login"

    open val salt: String
        get() = saltSupplier.get()
}
