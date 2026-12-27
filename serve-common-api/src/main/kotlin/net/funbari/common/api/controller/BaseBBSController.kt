package net.funbari.common.api.controller

import jakarta.servlet.http.HttpServletRequest
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.DefaultValue
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.MediaType
import net.funbari.common.api.annotation.LoginGuard
import net.funbari.common.api.annotation.Transactional
import net.funbari.common.api.annotation.VoidTo200
import net.funbari.common.api.service.ServletService
import net.funbari.common.bbs.model.BBSDetailResponse
import net.funbari.common.bbs.model.BBSResponseAddResponse
import net.funbari.common.bbs.model.BBSThreadListItem
import net.funbari.common.bbs.service.BBSService
import net.funbari.common.constant.CommonErrors
import net.funbari.common.doma.entity.auth.AuthUserEntity
import net.funbari.common.doma.entity.bbs.BBSResponseEntity
import net.funbari.common.doma.entity.bbs.BBSThreadEntity
import net.funbari.common.exceptions.BusinessException
import org.glassfish.jersey.media.multipart.FormDataContentDisposition
import org.glassfish.jersey.media.multipart.FormDataParam
import java.io.IOException
import java.io.InputStream

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@VoidTo200
@Transactional
@LoginGuard
abstract class BaseBBSController protected constructor(
    @JvmField protected val servletService: ServletService?,
    @JvmField protected val service: BBSService
) {
    @POST
    @Path("/add")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Throws(IOException::class)
    open fun addThread(
        @FormDataParam("kind") kind: String?,
        @FormDataParam("title") title: String?,
        @FormDataParam("text") text: String?,
        @FormDataParam("file1") file1Stream: InputStream?,
        @FormDataParam("file1") file1Detail: FormDataContentDisposition?,
        @FormDataParam("file2") file2Stream: InputStream?,
        @FormDataParam("file2") file2Detail: FormDataContentDisposition?,
        @FormDataParam("file3") file3Stream: InputStream?,
        @FormDataParam("file3") file3Detail: FormDataContentDisposition?,
        @Context request: HttpServletRequest
    ) {
        val ss = this.servletService!!
        val user = ss.getUser(request)
            ?: throw BusinessException(CommonErrors.CHECK, "ログインが必要です")
        val realPath = request.servletContext.getRealPath("/")

        val file1Text = ss.writeStreamFile(realPath, file1Stream, file1Detail)
        val file2Text = ss.writeStreamFile(realPath, file2Stream, file2Detail)
        val file3Text = ss.writeStreamFile(realPath, file3Stream, file3Detail)

        service.addThread(user, kind, title, text, file1Text, file2Text, file3Text)
    }

    @POST
    @Path("/delete")
    open fun deleteThread(
        @QueryParam("threadId") threadId: Int,
        @Context request: HttpServletRequest
    ) {
        val ss = this.servletService!!
        val user = ss.getUser(request)
        val detail = this.service.getDetail(threadId)
        if (detail == null || !canModify(user, detail.postUserId)) {
            throw BusinessException(CommonErrors.CHECK, "スレッド削除権限がありません")
        }
        this.service.deleteThread(threadId)

        val realPath = request.servletContext.getRealPath("/")
        ss.deleteFile(realPath, detail.attachFile1)
        ss.deleteFile(realPath, detail.attachFile2)
        ss.deleteFile(realPath, detail.attachFile3)
        val responses = detail.responses
        if (responses != null) {
            for (r in responses) {
                ss.deleteFile(realPath, r.attachFile1)
                ss.deleteFile(realPath, r.attachFile2)
                ss.deleteFile(realPath, r.attachFile3)
            }
        }
    }

    @GET
    @Path("/threads")
    open fun getThreads(
        @QueryParam("kind") @DefaultValue("all") kind: String?,
        @QueryParam("status") @DefaultValue("all") status: String?
    ): List<BBSThreadListItem> {
        return service.getThreads(kind, status)
    }

    @GET
    @Path("/detail")
    open fun getDetail(@QueryParam("threadId") threadId: Int): BBSDetailResponse? {
        return this.service.getDetail(threadId)
    }

    @POST
    @Path("/edit-body")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Throws(IOException::class)
    open fun editThread(
        @FormDataParam("threadId") threadId: Int,
        @FormDataParam("kind") kind: String?,
        @FormDataParam("title") title: String?,
        @FormDataParam("text") text: String?,
        @FormDataParam("file1") file1: String?,
        @FormDataParam("file2") file2: String?,
        @FormDataParam("file3") file3: String?,
        @FormDataParam("overrideFile1") overrideFile1Stream: InputStream?,
        @FormDataParam("overrideFile1") overrideFile1Detail: FormDataContentDisposition?,
        @FormDataParam("overrideFile2") overrideFile2Stream: InputStream?,
        @FormDataParam("overrideFile2") overrideFile2Detail: FormDataContentDisposition?,
        @FormDataParam("overrideFile3") overrideFile3Stream: InputStream?,
        @FormDataParam("overrideFile3") overrideFile3Detail: FormDataContentDisposition?,
        @Context request: HttpServletRequest
    ): BBSThreadEntity? {
        val ss = this.servletService!!
        val user = ss.getUser(request)
        val detail = service.getDetail(threadId)
        if (detail == null || !canModify(user, detail.postUserId)) {
            throw BusinessException(CommonErrors.CHECK, "スレッド編集権限がありません")
        }

        val realPath = request.servletContext.getRealPath("/")

        val file1Text = resolveAttachFile(realPath, detail.attachFile1, file1, overrideFile1Stream, overrideFile1Detail)
        val file2Text = resolveAttachFile(realPath, detail.attachFile2, file2, overrideFile2Stream, overrideFile2Detail)
        val file3Text = resolveAttachFile(realPath, detail.attachFile3, file3, overrideFile3Stream, overrideFile3Detail)

        return service.editThread(threadId, text, file1Text, file2Text, file3Text)
    }

    @POST
    @Path("/edit-header")
    open fun editHeader(
        @QueryParam("threadId") threadId: Int,
        @QueryParam("title") title: String?,
        @QueryParam("status") status: String?,
        @QueryParam("requestKind") requestKind: String?,
        @Context request: HttpServletRequest
    ) {
        val user = this.servletService!!.getUser(request)
        val detail = this.service.getDetail(threadId)
        if (detail == null || !canModify(user, detail.postUserId)) {
            throw BusinessException(CommonErrors.CHECK, "スレッドヘッダー編集権限がありません")
        }
        this.service.editHeader(threadId, title, status, requestKind)
    }

    @POST
    @Path("/response/add")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Throws(IOException::class)
    open fun addResponse(
        @FormDataParam("threadId") threadId: Int,
        @FormDataParam("text") text: String?,
        @FormDataParam("file1") file1Stream: InputStream?,
        @FormDataParam("file1") file1Detail: FormDataContentDisposition?,
        @FormDataParam("file2") file2Stream: InputStream?,
        @FormDataParam("file2") file2Detail: FormDataContentDisposition?,
        @FormDataParam("file3") file3Stream: InputStream?,
        @FormDataParam("file3") file3Detail: FormDataContentDisposition?,
        @Context request: HttpServletRequest
    ): BBSResponseAddResponse? {
        val ss = this.servletService!!
        val user = ss.getUser(request)
            ?: throw BusinessException(CommonErrors.CHECK, "ログインが必要です")
        val realPath = request.servletContext.getRealPath("/")

        val file1Text = ss.writeStreamFile(realPath, file1Stream, file1Detail)
        val file2Text = ss.writeStreamFile(realPath, file2Stream, file2Detail)
        val file3Text = ss.writeStreamFile(realPath, file3Stream, file3Detail)

        return service.addResponse(threadId, user, text, file1Text, file2Text, file3Text)
    }

    @POST
    @Path("/response/delete")
    open fun deleteResponse(
        @QueryParam("threadId") threadId: Int,
        @QueryParam("responseNo") responseNo: Int,
        @Context request: HttpServletRequest
    ) {
        val ss = this.servletService!!
        val user = ss.getUser(request)
        val resp = service.getResponse(threadId, responseNo)
        if (resp == null || !canModify(user, resp.postUserId)) {
            throw BusinessException(CommonErrors.CHECK, "レス削除権限がありません")
        }
        this.service.deleteResponse(threadId, responseNo)

        val realPath = request.servletContext.getRealPath("/")
        ss.deleteFile(realPath, resp.attachFile1)
        ss.deleteFile(realPath, resp.attachFile2)
        ss.deleteFile(realPath, resp.attachFile3)
    }

    @POST
    @Path("/response/edit")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Throws(IOException::class)
    open fun editResponse(
        @FormDataParam("threadId") threadId: Int,
        @FormDataParam("responseNo") responseNo: Int,
        @FormDataParam("text") text: String?,
        @FormDataParam("file1") file1: String?,
        @FormDataParam("file2") file2: String?,
        @FormDataParam("file3") file3: String?,
        @FormDataParam("overrideFile1") overrideFile1Stream: InputStream?,
        @FormDataParam("overrideFile1") overrideFile1Detail: FormDataContentDisposition?,
        @FormDataParam("overrideFile2") overrideFile2Stream: InputStream?,
        @FormDataParam("overrideFile2") overrideFile2Detail: FormDataContentDisposition?,
        @FormDataParam("overrideFile3") overrideFile3Stream: InputStream?,
        @FormDataParam("overrideFile3") overrideFile3Detail: FormDataContentDisposition?,
        @Context request: HttpServletRequest
    ): BBSResponseEntity? {
        val user = this.servletService!!.getUser(request)
        val resp = service.getResponse(threadId, responseNo)
        if (resp == null || !canModify(user, resp.postUserId)) {
            throw BusinessException(CommonErrors.CHECK, "レス編集権限がありません")
        }

        val realPath = request.servletContext.getRealPath("/")

        val attachFile1 = resolveAttachFile(realPath, resp.attachFile1, file1, overrideFile1Stream, overrideFile1Detail)
        val attachFile2 = resolveAttachFile(realPath, resp.attachFile2, file2, overrideFile2Stream, overrideFile2Detail)
        val attachFile3 = resolveAttachFile(realPath, resp.attachFile3, file3, overrideFile3Stream, overrideFile3Detail)

        return this.service.editResponse(threadId, responseNo, text, attachFile1, attachFile2, attachFile3)
    }

    @Throws(IOException::class)
    private fun resolveAttachFile(
        realPath: String,
        dbOriginalFile: String?,
        requestedFile: String?,
        stream: InputStream?,
        detail: FormDataContentDisposition?
    ): String? {
        val ss = this.servletService!!
        if (detail == null || detail.fileName == null || detail.fileName.isEmpty()) {
            if (requestedFile.isNullOrBlank()) {
                if (!dbOriginalFile.isNullOrBlank()) {
                    ss.deleteFile(realPath, dbOriginalFile)
                }
                return null
            }
            return dbOriginalFile
        }
        val newFile = ss.writeStreamFile(realPath, stream, detail)
        if (newFile != null && !dbOriginalFile.isNullOrBlank() && dbOriginalFile != newFile) {
            ss.deleteFile(realPath, dbOriginalFile)
        }
        return newFile
    }

    private fun canModify(user: AuthUserEntity?, ownerUserId: Int?): Boolean {
        if (user == null || ownerUserId == null) {
            return false
        }
        if (user.isAdmin == true) {
            return true
        }
        return user.userId == ownerUserId
    }
}
