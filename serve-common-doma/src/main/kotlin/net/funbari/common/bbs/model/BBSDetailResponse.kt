package net.funbari.common.bbs.model

import java.time.LocalDateTime
import net.funbari.common.doma.spec.bbs.BBSResponseDetailSpec

open class BBSDetailResponse {
    open var threadId: Int? = null
    open var requestKind: String? = null
    open var postUserId: Int? = null
    open var title: String? = null
    open var text: String? = null
    open var status: String? = null
    open var userName: String? = null
    open var createTime: LocalDateTime? = null
    open var attachFile1: String? = null
    open var attachFile2: String? = null
    open var attachFile3: String? = null
    open var responses: MutableList<BBSResponseDetailSpec> = ArrayList()

    open fun addResponse(add: BBSResponseDetailSpec) {
        this.responses.add(add)
    }
}
