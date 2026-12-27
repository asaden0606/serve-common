package net.funbari.common.bbs.service

import java.time.LocalDateTime
import net.funbari.common.bbs.model.BBSDetailResponse
import net.funbari.common.bbs.model.BBSResponseAddResponse
import net.funbari.common.bbs.model.BBSThreadListItem
import net.funbari.common.constant.CommonErrors
import net.funbari.common.doma.dao.bbs.BBSResponseDao
import net.funbari.common.doma.dao.bbs.BBSThreadDao
import net.funbari.common.doma.entity.auth.AuthUserEntity
import net.funbari.common.doma.entity.bbs.BBSResponseEntity
import net.funbari.common.doma.entity.bbs.BBSThreadEntity
import net.funbari.common.doma.spec.bbs.BBSThreadListSpec
import net.funbari.common.exceptions.BusinessException
import org.seasar.doma.jdbc.Config

open class BBSService(
    private val bbsThreadDao: BBSThreadDao,
    private val bbsResponseDao: BBSResponseDao,
) {
    constructor(domaConfig: Config) : this(
        createDao(domaConfig, "net.funbari.common.doma.dao.bbs.BBSThreadDaoImpl", BBSThreadDao::class.java),
        createDao(domaConfig, "net.funbari.common.doma.dao.bbs.BBSResponseDaoImpl", BBSResponseDao::class.java),
    )

    open fun getThreads(kind: String?, status: String?): List<BBSThreadListItem> =
        bbsThreadDao.selectThreads(kind, status).map(::toThreadListItem)

    private fun toThreadListItem(thread: BBSThreadListSpec): BBSThreadListItem =
        BBSThreadListItem().apply {
            threadId = thread.threadId
            requestKind = thread.requestKind
            title = thread.title
            status = thread.status
            resNum = thread.resNum
            userName = thread.userName
            updateTime = thread.updateTime
        }

    open fun deleteResponse(threadId: Int, responseNo: Int) {
        val deleteResponse = BBSResponseEntity()
        deleteResponse.threadId = threadId
        deleteResponse.responseNo = responseNo
        if (bbsResponseDao.delete(deleteResponse) != 1) {
            throw BusinessException(CommonErrors.SQL_DELETE, "BBSレス")
        }

        bbsResponseDao.updateResNum(threadId)
    }

    open fun editHeader(threadId: Int, title: String?, status: String?, kind: String?) {
        val thread = BBSThreadEntity()
        thread.threadId = threadId
        thread.title = title
        thread.status = status
        thread.requestKind = kind
        thread.updateTime = LocalDateTime.now()

        if (bbsThreadDao.updateHeader(thread) != 1) {
            throw BusinessException(CommonErrors.SQL_UPDATE, "BBS")
        }
    }

    open fun editThread(
        threadId: Int,
        text: String?,
        file1: String?,
        file2: String?,
        file3: String?,
    ): BBSThreadEntity {
        val thread = BBSThreadEntity()
        thread.threadId = threadId
        thread.text = text
        thread.attachFile1 = file1
        thread.attachFile2 = file2
        thread.attachFile3 = file3

        if (bbsThreadDao.updateBody(thread) != 1) {
            throw BusinessException(CommonErrors.SQL_UPDATE, "BBS")
        }

        return thread
    }

    open fun addThread(
        user: AuthUserEntity,
        kind: String?,
        title: String?,
        text: String?,
        file1: String?,
        file2: String?,
        file3: String?,
    ): Int {
        val threadId = this.bbsThreadDao.nextId()

        val addThread = BBSThreadEntity()
        addThread.threadId = threadId
        addThread.requestKind = kind
        addThread.title = title
        addThread.text = text
        addThread.postUserId = user.userId
        addThread.status = "active"
        addThread.resNum = 0
        addThread.createTime = LocalDateTime.now()
        addThread.lastUserId = user.userId
        addThread.updateTime = addThread.createTime
        addThread.attachFile1 = file1
        addThread.attachFile2 = file2
        addThread.attachFile3 = file3

        if (bbsThreadDao.insert(addThread) != 1) {
            throw BusinessException(CommonErrors.SQL_INSERT, "BBS")
        }

        return threadId
    }

    open fun getDetail(threadId: Int): BBSDetailResponse {
        val detail = bbsThreadDao.selectDetail(threadId)
            ?: throw BusinessException(CommonErrors.SQL_SELECT, "BBS thread")
        val result = BBSDetailResponse()
        result.threadId = detail.threadId
        result.requestKind = detail.requestKind
        result.postUserId = detail.postUserId
        result.title = detail.title
        result.text = detail.text
        result.status = detail.status
        result.userName = detail.userName
        result.attachFile1 = detail.attachFile1
        result.attachFile2 = detail.attachFile2
        result.attachFile3 = detail.attachFile3
        result.createTime = detail.createTime

        for (resp in bbsResponseDao.selectResponses(threadId)) {
            result.addResponse(resp)
        }

        return result
    }

    open fun deleteThread(threadId: Int) {
        for (resp in bbsResponseDao.selectResponses(threadId)) {
            val deleteResp = BBSResponseEntity()
            deleteResp.threadId = threadId
            deleteResp.responseNo = resp.responseNo ?: 0
            bbsResponseDao.delete(deleteResp)
        }
        val thread = BBSThreadEntity()
        thread.threadId = threadId
        if (bbsThreadDao.delete(thread) != 1) {
            throw BusinessException(CommonErrors.SQL_DELETE, "BBS")
        }
    }

    open fun getResponse(threadId: Int, responseNo: Int): BBSResponseEntity? =
        bbsResponseDao.selectById(threadId, responseNo)

    open fun editResponse(
        threadId: Int,
        responseNo: Int,
        text: String?,
        attachFile1: String?,
        attachFile2: String?,
        attachFile3: String?,
    ): BBSResponseEntity {
        val editResponse = BBSResponseEntity()
        editResponse.threadId = threadId
        editResponse.responseNo = responseNo
        editResponse.text = text
        editResponse.attachFile1 = attachFile1
        editResponse.attachFile2 = attachFile2
        editResponse.attachFile3 = attachFile3

        if (bbsResponseDao.update(editResponse) != 1) {
            throw BusinessException(CommonErrors.SQL_UPDATE, "BBSレス")
        }

        bbsResponseDao.updateResNum(threadId)

        return editResponse
    }

    open fun addResponse(
        threadId: Int,
        user: AuthUserEntity,
        text: String?,
        file1: String?,
        file2: String?,
        file3: String?,
    ): BBSResponseAddResponse {
        val responseNo = bbsResponseDao.nextResponseNo(threadId)
        val userId = user.userId
        val addResponse = BBSResponseEntity()
        addResponse.threadId = threadId
        addResponse.responseNo = responseNo
        addResponse.text = text
        addResponse.postUserId = userId
        addResponse.createTime = LocalDateTime.now()
        addResponse.attachFile1 = file1
        addResponse.attachFile2 = file2
        addResponse.attachFile3 = file3

        if (bbsResponseDao.insert(addResponse) != 1) {
            throw BusinessException(CommonErrors.SQL_INSERT, "BBSレス")
        }

        bbsResponseDao.updateResNum(threadId)

        val responseJson = BBSResponseAddResponse()
        responseJson.responseNo = responseNo
        responseJson.text = text
        responseJson.postUserId = userId
        responseJson.userName = user.userName
        responseJson.createTime = addResponse.createTime
        responseJson.attachFile1 = addResponse.attachFile1
        responseJson.attachFile2 = addResponse.attachFile2
        responseJson.attachFile3 = addResponse.attachFile3

        return responseJson
    }

    companion object {
        private fun <T> createDao(domaConfig: Config, implClassName: String, expectedType: Class<T>): T {
            val implClass = Class.forName(implClassName)
            val instance = implClass.getConstructor(Config::class.java).newInstance(domaConfig)
            return expectedType.cast(instance)
        }
    }
}
