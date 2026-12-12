package net.funbari.common.api.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import net.funbari.common.api.annotation.LoginGuard;
import net.funbari.common.api.annotation.Transactional;
import net.funbari.common.api.annotation.VoidTo200;
import net.funbari.common.mail.AuthMailSender;
import net.funbari.common.api.service.ServletService;
import net.funbari.common.auth.model.HasSessionResponse;
import net.funbari.common.auth.model.LoginRequest;
import net.funbari.common.auth.model.LoginResponse;
import net.funbari.common.auth.model.ResetPasswordRequest;
import net.funbari.common.auth.model.SignupRequest;
import net.funbari.common.auth.service.AuthService;
import net.funbari.common.constant.CommonErrors;
import net.funbari.common.doma.entity.auth.AuthResetPasswordEntity;
import net.funbari.common.doma.entity.auth.AuthSignupEntity;
import net.funbari.common.doma.entity.auth.AuthUserEntity;
import net.funbari.common.exceptions.BusinessException;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@VoidTo200
@Transactional
public abstract class BaseAuthController {
    protected final AuthService authService;
    protected final ServletService servletService;
    protected final AuthMailSender mailSenderService;

    protected BaseAuthController(
            AuthService authService,
            ServletService servletService,
            AuthMailSender mailSenderService) {
        this.authService = authService;
        this.servletService = servletService;
        this.mailSenderService = mailSenderService;
    }

    @GET
    @Path("/has")
    public HasSessionResponse has(@HeaderParam("Authorization") String authHeader) {
        return this.authService.validateToken(authHeader);
    }

    @POST
    @Path("/login")
    public LoginResponse login(LoginRequest req) {
        if (req == null || req.email() == null || req.email().isBlank()
                || req.password() == null || req.password().isEmpty()) {
            throw new BusinessException(CommonErrors.INVALID_DATA, "メールアドレスとパスワードを入力してください");
        }
        var hash = this.authService.createPasswordHash(req.password());
        var users = this.authService.selectLoginUserByEmail(req.email());
        return this.authService.login(users, hash);
    }

    @POST
    @Path("/logout")
    public void logout(@Context HttpServletRequest request) {
        servletService.logout(request);
    }

    @GET
    @Path("/profile")
    @LoginGuard
    public AuthUserEntity profile(
            @QueryParam("userId") int userId,
            @Context HttpServletRequest request) {
        this.servletService.requireOwnerOrAdmin(request, userId, "プロファイル閲覧権限がありません");
        return authService.getProfile(userId);
    }

    @POST
    @Path("/signup/create1")
    public void signup1(
            @QueryParam("emailAddress") String emailAddress,
            @Context HttpServletRequest request) {
        var signupKey = this.authService.createSignupKey(emailAddress);
        var hostname = servletService.getHostname(request);
        this.mailSenderService.sendCreate1(hostname, signupKey, emailAddress);
    }

    @POST
    @Path("/signup/create2")
    public LoginResponse signup2(SignupRequest req) {
        if (req == null) {
            throw new BusinessException(CommonErrors.INVALID_DATA, "リクエスト情報がありません");
        }
        var signUpInfo = this.authService.signup2(req.key(), req.password(), req.userName());
        return this.authService.login(signUpInfo.getUsers(), signUpInfo.getHash());
    }

    @GET
    @Path("/signup/getInfo")
    public AuthSignupEntity getInfo(@QueryParam("key") String key) {
        return this.authService.getSignupInfo(key);
    }

    @POST
    @Path("/reset_password/create1")
    public void resetPassword1(
            @QueryParam("emailAddress") String emailAddress,
            @Context HttpServletRequest request) {
        var hostname = this.servletService.getHostname(request);
        var resetKey = this.authService.createResetPasswordKey(emailAddress);
        this.mailSenderService.sendResetPassword(hostname, resetKey, emailAddress);
    }

    @POST
    @Path("/reset_password/create2")
    public void resetPassword2(ResetPasswordRequest req) {
        if (req == null) {
            throw new BusinessException(CommonErrors.INVALID_DATA, "リクエスト情報がありません");
        }
        this.authService.resetPassword(req.key(), req.password());
    }

    @GET
    @Path("/reset_password/getInfo")
    public AuthResetPasswordEntity getResetPasswordInfo(@QueryParam("key") String key) {
        return this.authService.resetPasswordGet(key);
    }

    @POST
    @Path("/auto_login")
    public LoginResponse autoPassword(
            @QueryParam("userId") int userId,
            @QueryParam("passwordHash") String passwordHash) {
        var users = this.authService.selectLoginUserById(userId);
        return this.authService.login(users, passwordHash);
    }
}
