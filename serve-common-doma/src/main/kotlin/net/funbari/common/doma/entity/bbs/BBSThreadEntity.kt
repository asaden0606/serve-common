package net.funbari.common.doma.entity.bbs

import org.seasar.doma.Column
import org.seasar.doma.Entity
import org.seasar.doma.Id
import org.seasar.doma.Table
import java.time.LocalDateTime

@Table(name = "bbs_thread")
@Entity
class BBSThreadEntity {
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

    @Column(name = "res_num")
    var resNum: Int? = null

    @Column(name = "attach_file1")
    var attachFile1: String? = null

    @Column(name = "attach_file2")
    var attachFile2: String? = null

    @Column(name = "attach_file3")
    var attachFile3: String? = null

    @Column(name = "last_user_id")
    var lastUserId: Int? = null

    @Column(name = "update_time")
    var updateTime: LocalDateTime? = null
}
