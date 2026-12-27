package net.funbari.common.doma.spec.auth

import org.seasar.doma.Column
import org.seasar.doma.Entity

@Entity
class AdminUserListSpec {
    @Column(name = "user_id")
    var userId: Int? = null

    @Column(name = "user_name")
    var userName: String? = null

    @Column(name = "email")
    var email: String? = null

    @Column(name = "is_admin")
    var isAdmin: Boolean? = null
}
