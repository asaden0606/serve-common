package net.funbari.common.api.controller;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import net.funbari.common.api.annotation.LoginGuard;
import net.funbari.common.api.annotation.Transactional;
import net.funbari.common.api.annotation.VoidTo200;
import net.funbari.common.api.service.ServletService;
import net.funbari.common.bbs.model.BBSDetailResponse;
import net.funbari.common.bbs.model.BBSResponseAddResponse;
import net.funbari.common.bbs.model.BBSThreadListItem;
import net.funbari.common.bbs.service.BBSService;
import net.funbari.common.constant.CommonErrors;
import net.funbari.common.doma.entity.auth.AuthUserEntity;
import net.funbari.common.doma.entity.bbs.BBSResponseEntity;
import net.funbari.common.doma.entity.bbs.BBSThreadEntity;
import net.funbari.common.exceptions.BusinessException;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@VoidTo200
@Transactional
@LoginGuard
public abstract class BaseBBSController {
    protected final BBSService service;
    protected final ServletService servletService;

    protected BaseBBSController(ServletService servletService, BBSService service) {
        this.servletService = servletService;
        this.service = service;
    }

    @POST
    @Path("/add")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public void addThread(
            @FormDataParam("kind") String kind,
            @FormDataParam("title") String title,
            @FormDataParam("text") String text,
            @FormDataParam("file1") InputStream file1Stream,
            @FormDataParam("file1") FormDataContentDisposition file1Detail,
            @FormDataParam("file2") InputStream file2Stream,
            @FormDataParam("file2") FormDataContentDisposition file2Detail,
            @FormDataParam("file3") InputStream file3Stream,
            @FormDataParam("file3") FormDataContentDisposition file3Detail,
            @Context HttpServletRequest request) throws IOException {
        var user = this.servletService.getUser(request);
        var realPath = request.getServletContext().getRealPath("/");

        var file1Text = servletService.writeStreamFile(realPath, file1Stream, file1Detail);
        var file2Text = servletService.writeStreamFile(realPath, file2Stream, file2Detail);
        var file3Text = servletService.writeStreamFile(realPath, file3Stream, file3Detail);

        service.addThread(user, kind, title, text, file1Text, file2Text, file3Text);
    }

    @POST
    @Path("/delete")
    public void deleteThread(
            @QueryParam("threadId") int threadId,
            @Context HttpServletRequest request) {
        var user = servletService.getUser(request);
        var detail = this.service.getDetail(threadId);
        if (detail == null || !canModify(user, detail.getPostUserId())) {
            throw new BusinessException(CommonErrors.CHECK, "スレッド削除権限がありません");
        }
        this.service.deleteThread(threadId);

        var realPath = request.getServletContext().getRealPath("/");
        servletService.deleteFile(realPath, detail.getAttachFile1());
        servletService.deleteFile(realPath, detail.getAttachFile2());
        servletService.deleteFile(realPath, detail.getAttachFile3());
        if (detail.getResponses() != null) {
            for (var r : detail.getResponses()) {
                servletService.deleteFile(realPath, r.getAttachFile1());
                servletService.deleteFile(realPath, r.getAttachFile2());
                servletService.deleteFile(realPath, r.getAttachFile3());
            }
        }
    }

    @GET
    @Path("/threads")
    public List<BBSThreadListItem> getThreads(
            @QueryParam("kind") @DefaultValue("all") String kind,
            @QueryParam("status") @DefaultValue("all") String status) {
        return service.getThreads(kind, status);
    }

    @GET
    @Path("/detail")
    public BBSDetailResponse getDetail(@QueryParam("threadId") int threadId) {
        return this.service.getDetail(threadId);
    }

    @POST
    @Path("/edit-body")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public BBSThreadEntity editThread(
            @FormDataParam("threadId") int threadId,
            @FormDataParam("kind") String kind,
            @FormDataParam("title") String title,
            @FormDataParam("text") String text,
            @FormDataParam("file1") String file1,
            @FormDataParam("file2") String file2,
            @FormDataParam("file3") String file3,
            @FormDataParam("overrideFile1") InputStream overrideFile1Stream,
            @FormDataParam("overrideFile1") FormDataContentDisposition overrideFile1Detail,
            @FormDataParam("overrideFile2") InputStream overrideFile2Stream,
            @FormDataParam("overrideFile2") FormDataContentDisposition overrideFile2Detail,
            @FormDataParam("overrideFile3") InputStream overrideFile3Stream,
            @FormDataParam("overrideFile3") FormDataContentDisposition overrideFile3Detail,
            @Context HttpServletRequest request) throws IOException {
        var user = servletService.getUser(request);
        var detail = service.getDetail(threadId);
        if (detail == null || !canModify(user, detail.getPostUserId())) {
            throw new BusinessException(CommonErrors.CHECK, "スレッド編集権限がありません");
        }

        var realPath = request.getServletContext().getRealPath("/");

        var file1Text = resolveAttachFile(realPath, detail.getAttachFile1(), file1, overrideFile1Stream, overrideFile1Detail);
        var file2Text = resolveAttachFile(realPath, detail.getAttachFile2(), file2, overrideFile2Stream, overrideFile2Detail);
        var file3Text = resolveAttachFile(realPath, detail.getAttachFile3(), file3, overrideFile3Stream, overrideFile3Detail);

        return service.editThread(threadId, text, file1Text, file2Text, file3Text);
    }

    @POST
    @Path("/edit-header")
    public void editHeader(
            @QueryParam("threadId") int threadId,
            @QueryParam("title") String title,
            @QueryParam("status") String status,
            @QueryParam("requestKind") String requestKind,
            @Context HttpServletRequest request) {
        var user = servletService.getUser(request);
        var detail = this.service.getDetail(threadId);
        if (detail == null || !canModify(user, detail.getPostUserId())) {
            throw new BusinessException(CommonErrors.CHECK, "スレッドヘッダー編集権限がありません");
        }
        this.service.editHeader(threadId, title, status, requestKind);
    }

    @POST
    @Path("/response/add")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public BBSResponseAddResponse addResponse(
            @FormDataParam("threadId") int threadId,
            @FormDataParam("text") String text,
            @FormDataParam("file1") InputStream file1Stream,
            @FormDataParam("file1") FormDataContentDisposition file1Detail,
            @FormDataParam("file2") InputStream file2Stream,
            @FormDataParam("file2") FormDataContentDisposition file2Detail,
            @FormDataParam("file3") InputStream file3Stream,
            @FormDataParam("file3") FormDataContentDisposition file3Detail,
            @Context HttpServletRequest request) throws IOException {
        var user = servletService.getUser(request);
        var realPath = request.getServletContext().getRealPath("/");

        var file1Text = servletService.writeStreamFile(realPath, file1Stream, file1Detail);
        var file2Text = servletService.writeStreamFile(realPath, file2Stream, file2Detail);
        var file3Text = servletService.writeStreamFile(realPath, file3Stream, file3Detail);

        return service.addResponse(threadId, user, text, file1Text, file2Text, file3Text);
    }

    @POST
    @Path("/response/delete")
    public void deleteResponse(
            @QueryParam("threadId") int threadId,
            @QueryParam("responseNo") int responseNo,
            @Context HttpServletRequest request) {
        var user = servletService.getUser(request);
        var resp = service.getResponse(threadId, responseNo);
        if (resp == null || !canModify(user, resp.getPostUserId())) {
            throw new BusinessException(CommonErrors.CHECK, "レス削除権限がありません");
        }
        this.service.deleteResponse(threadId, responseNo);

        var realPath = request.getServletContext().getRealPath("/");
        servletService.deleteFile(realPath, resp.getAttachFile1());
        servletService.deleteFile(realPath, resp.getAttachFile2());
        servletService.deleteFile(realPath, resp.getAttachFile3());
    }

    @POST
    @Path("/response/edit")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public BBSResponseEntity editResponse(
            @FormDataParam("threadId") int threadId,
            @FormDataParam("responseNo") int responseNo,
            @FormDataParam("text") String text,
            @FormDataParam("file1") String file1,
            @FormDataParam("file2") String file2,
            @FormDataParam("file3") String file3,
            @FormDataParam("overrideFile1") InputStream overrideFile1Stream,
            @FormDataParam("overrideFile1") FormDataContentDisposition overrideFile1Detail,
            @FormDataParam("overrideFile2") InputStream overrideFile2Stream,
            @FormDataParam("overrideFile2") FormDataContentDisposition overrideFile2Detail,
            @FormDataParam("overrideFile3") InputStream overrideFile3Stream,
            @FormDataParam("overrideFile3") FormDataContentDisposition overrideFile3Detail,
            @Context HttpServletRequest request) throws IOException {
        var user = servletService.getUser(request);
        var resp = service.getResponse(threadId, responseNo);
        if (resp == null || !canModify(user, resp.getPostUserId())) {
            throw new BusinessException(CommonErrors.CHECK, "レス編集権限がありません");
        }

        var realPath = request.getServletContext().getRealPath("/");

        var attachFile1 = resolveAttachFile(realPath, resp.getAttachFile1(), file1, overrideFile1Stream, overrideFile1Detail);
        var attachFile2 = resolveAttachFile(realPath, resp.getAttachFile2(), file2, overrideFile2Stream, overrideFile2Detail);
        var attachFile3 = resolveAttachFile(realPath, resp.getAttachFile3(), file3, overrideFile3Stream, overrideFile3Detail);

        return this.service.editResponse(threadId, responseNo, text, attachFile1, attachFile2, attachFile3);
    }

    private String resolveAttachFile(String realPath, String dbOriginalFile, String requestedFile, InputStream stream, FormDataContentDisposition detail) throws IOException {
        if (detail == null || detail.getFileName() == null || detail.getFileName().isEmpty()) {
            if (requestedFile == null || requestedFile.isBlank()) {
                if (dbOriginalFile != null && !dbOriginalFile.isBlank()) {
                    servletService.deleteFile(realPath, dbOriginalFile);
                }
                return null;
            }
            return dbOriginalFile;
        }
        String newFile = servletService.writeStreamFile(realPath, stream, detail);
        if (newFile != null && dbOriginalFile != null && !dbOriginalFile.isBlank() && !dbOriginalFile.equals(newFile)) {
            servletService.deleteFile(realPath, dbOriginalFile);
        }
        return newFile;
    }

    private boolean canModify(AuthUserEntity user, Integer ownerUserId) {
        if (user == null || ownerUserId == null) {
            return false;
        }
        if (Boolean.TRUE.equals(user.getIsAdmin())) {
            return true;
        }
        return Objects.equals(user.getUserId(), ownerUserId);
    }
}
