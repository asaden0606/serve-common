package net.funbari.common.doma.entity.bbs

import org.seasar.doma.Column
import org.seasar.doma.Entity
import org.seasar.doma.Id
import org.seasar.doma.Table
import java.time.LocalDateTime

@Table(name = "bbs_response")
@Entity
class BBSResponseEntity {
    @Id
    @Column(name = "thread_id")
    var threadId: Int = 0

    @Id
    @Column(name = "response_no")
    var responseNo: Int = 0

    @Column(name = "text")
    var text: String? = null

    @Column(name = "post_user_id")
    var postUserId: Int? = null

    @Column(name = "create_time")
    var createTime: LocalDateTime? = null

    @Column(name = "attach_file1")
    var attachFile1: String? = null

    @Column(name = "attach_file2")
    var attachFile2: String? = null

    @Column(name = "attach_file3")
    var attachFile3: String? = null
}
