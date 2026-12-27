package net.funbari.common.doma.entity.auth

import org.seasar.doma.Column
import org.seasar.doma.Entity
import org.seasar.doma.Id
import org.seasar.doma.Table

@Table(name = "auth_user")
@Entity
class AuthUserEntity {
    @Id
    @Column(name = "user_id")
    var userId: Int? = null

    @Column(name = "user_name")
    var userName: String? = null

    @Column(name = "password_hash")
    var passwordHash: String? = null

    @Column(name = "email")
    var email: String? = null

    @Column(name = "is_admin")
    var isAdmin: Boolean? = null
}
