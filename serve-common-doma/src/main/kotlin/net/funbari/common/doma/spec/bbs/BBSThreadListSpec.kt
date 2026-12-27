package net.funbari.common.doma.spec.bbs

import org.seasar.doma.Column
import org.seasar.doma.Entity
import org.seasar.doma.Id
import java.time.LocalDateTime

@Entity
class BBSThreadListSpec {
    @Id
    @Column(name = "thread_id")
    var threadId: Int? = null

    @Column(name = "request_kind")
    var requestKind: String? = null

    @Column(name = "title")
    var title: String? = null

    @Column(name = "status")
    var status: String? = null

    @Column(name = "res_num")
    var resNum: Int? = null

    @Column(name = "user_name")
    var userName: String? = null

    @Column(name = "update_time")
    var updateTime: LocalDateTime? = null
}
