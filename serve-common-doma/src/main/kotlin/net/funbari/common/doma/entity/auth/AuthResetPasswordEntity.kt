package net.funbari.common.doma.entity.auth

import org.seasar.doma.Column
import org.seasar.doma.Entity
import org.seasar.doma.Id
import org.seasar.doma.Table
import java.time.LocalDateTime

@Table(name = "auth_reset_password")
@Entity
class AuthResetPasswordEntity {
    @Id
    @Column(name = "reset_key")
    var resetKey: String = ""

    @Column(name = "email")
    var email: String? = null

    @Column(name = "created_at")
    var createdAt: LocalDateTime? = null

    @Column(name = "enabled")
    var enabled: Boolean? = null
}
