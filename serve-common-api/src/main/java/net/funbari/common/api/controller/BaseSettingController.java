package net.funbari.common.api.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import net.funbari.common.api.annotation.LoginGuard;
import net.funbari.common.api.annotation.Transactional;
import net.funbari.common.api.annotation.VoidTo200;
import net.funbari.common.api.service.ServletService;
import net.funbari.common.auth.model.DeleteUserRequest;
import net.funbari.common.auth.model.EditPasswordRequest;
import net.funbari.common.auth.model.EditUserRequest;
import net.funbari.common.auth.service.AuthService;
import net.funbari.common.constant.CommonErrors;
import net.funbari.common.exceptions.BusinessException;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@VoidTo200
@Transactional
@LoginGuard
public abstract class BaseSettingController {
    protected final AuthService authService;
    protected final ServletService servletService;

    protected BaseSettingController(AuthService authService, ServletService servletService) {
        this.authService = authService;
        this.servletService = servletService;
    }

    @POST
    @Path("/users/delete_user")
    public void deleteUser(
            DeleteUserRequest req,
            @Context HttpServletRequest request) {
        if (req == null) {
            throw new BusinessException(CommonErrors.INVALID_DATA, "リクエスト情報がありません");
        }
        this.servletService.requireOwnerOrAdmin(request, req.deletedUserId(), "ユーザー削除権限がありません");
        this.authService.deleteUser(req.deletedUserId());
    }

    @POST
    @Path("/users/edit_password")
    public void editPassword(
            EditPasswordRequest req,
            @Context HttpServletRequest request) {
        if (req == null) {
            throw new BusinessException(CommonErrors.INVALID_DATA, "リクエスト情報がありません");
        }
        this.servletService.requireOwnerOrAdmin(request, req.userId(), "パスワード変更権限がありません");
        this.authService.editPassword(req.password(), req.userId());
    }

    @POST
    @Path("/users/edit_user")
    public void editUser(
            EditUserRequest req,
            @Context HttpServletRequest request) {
        if (req == null) {
            throw new BusinessException(CommonErrors.INVALID_DATA, "リクエスト情報がありません");
        }
        var user = this.servletService.requireOwnerOrAdmin(request, req.userId(), "ユーザー情報変更権限がありません");
        this.authService.editUser(req.userId(), req.userName(), req.email());
        if (Boolean.TRUE.equals(user.getIsAdmin())) {
            this.authService.updateIsAdmin(req.isAdmin(), req.userId());
        }
    }
}
