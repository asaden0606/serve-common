package net.funbari.common.bbs.model

import java.time.LocalDateTime

open class BBSThreadListItem {
    open var threadId: Int? = null
    open var requestKind: String? = null
    open var title: String? = null
    open var status: String? = null
    open var resNum: Int? = null
    open var userName: String? = null
    open var updateTime: LocalDateTime? = null
}
