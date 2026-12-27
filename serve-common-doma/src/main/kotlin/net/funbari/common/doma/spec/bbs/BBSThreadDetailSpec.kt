package net.funbari.common.doma.spec.bbs

import org.seasar.doma.Column
import org.seasar.doma.Entity
import org.seasar.doma.Id
import java.time.LocalDateTime

@Entity
class BBSThreadDetailSpec {
    @Id
    @Column(name = "thread_id")
    var threadId: Int? = null

    @Column(name = "request_kind")
    var requestKind: String? = null

    @Column(name = "post_user_id")
    var postUserId: Int? = null

    @Column(name = "title")
    var title: String? = null

    @Column(name = "text")
    var text: String? = null

    @Column(name = "status")
    var status: String? = null

    @Column(name = "create_time")
    var createTime: LocalDateTime? = null

    @Column(name = "attach_file1")
    var attachFile1: String? = null

    @Column(name = "attach_file2")
    var attachFile2: String? = null

    @Column(name = "attach_file3")
    var attachFile3: String? = null

    @Column(name = "user_name")
    var userName: String? = null
}
