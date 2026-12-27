package net.funbari.common.bbs.model

import java.time.LocalDateTime

open class BBSResponseAddResponse {
    open var responseNo: Int? = null
    open var text: String? = null
    open var createTime: LocalDateTime? = null
    open var postUserId: Int? = null
    open var userName: String? = null
    open var attachFile1: String? = null
    open var attachFile2: String? = null
    open var attachFile3: String? = null
}
