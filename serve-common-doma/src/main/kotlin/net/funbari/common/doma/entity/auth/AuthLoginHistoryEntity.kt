package net.funbari.common.doma.entity.auth

import org.seasar.doma.Column
import org.seasar.doma.Entity
import org.seasar.doma.Id
import org.seasar.doma.Table
import java.time.LocalDateTime

@Table(name = "auth_login_history")
@Entity
class AuthLoginHistoryEntity {
    @Id
    @Column(name = "session_id")
    var sessionId: String = ""

    @Column(name = "ip_addr")
    var ipAddr: String? = null

    @Column(name = "user_id")
    var userId: Int? = null

    @Column(name = "login_date")
    var loginDate: LocalDateTime? = null

    @Column(name = "logout_date")
    var logoutDate: LocalDateTime? = null
}
