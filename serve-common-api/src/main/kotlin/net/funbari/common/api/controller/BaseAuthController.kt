package net.funbari.common.api.controller

import jakarta.servlet.http.HttpServletRequest
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.HeaderParam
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
import net.funbari.common.auth.model.HasSessionResponse
import net.funbari.common.auth.model.LoginRequest
import net.funbari.common.auth.model.LoginResponse
import net.funbari.common.auth.model.ResetPasswordRequest
import net.funbari.common.auth.model.SignupRequest
import net.funbari.common.auth.service.AuthService
import net.funbari.common.constant.CommonErrors
import net.funbari.common.doma.entity.auth.AuthResetPasswordEntity
import net.funbari.common.doma.entity.auth.AuthSignupEntity
import net.funbari.common.doma.entity.auth.AuthUserEntity
import net.funbari.common.exceptions.BusinessException
import net.funbari.common.mail.AuthMailSender

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@VoidTo200
@Transactional
abstract class BaseAuthController protected constructor(
    @JvmField protected val authService: AuthService,
    @JvmField protected val servletService: ServletService?,
    @JvmField protected val mailSenderService: AuthMailSender?
) {
    @GET
    @Path("/has")
    open fun has(@HeaderParam("Authorization") authHeader: String?): HasSessionResponse? {
        return this.authService.validateToken(authHeader)
    }

    @POST
    @Path("/login")
    open fun login(req: LoginRequest?): LoginResponse {
        val email = req?.email
        val password = req?.password
        if (email.isNullOrBlank() || password.isNullOrEmpty()) {
            throw BusinessException(CommonErrors.INVALID_DATA, "メールアドレスとパスワードを入力してください")
        }
        val hash = this.authService.createPasswordHash(password)
        val users = this.authService.selectLoginUserByEmail(email)
            ?: throw BusinessException(CommonErrors.LOGIN)
        return this.authService.login(users, hash)
    }

    @POST
    @Path("/logout")
    open fun logout(@Context request: HttpServletRequest) {
        servletService?.logout(request)
    }

    @GET
    @Path("/profile")
    @LoginGuard
    open fun profile(
        @QueryParam("userId") userId: Int,
        @Context request: HttpServletRequest?
    ): AuthUserEntity? {
        this.servletService!!.requireOwnerOrAdmin(request, userId, "プロファイル閲覧権限がありません")
        return authService.getProfile(userId)
    }

    @POST
    @Path("/signup/create1")
    open fun signup1(
        @QueryParam("emailAddress") emailAddress: String?,
        @Context request: HttpServletRequest
    ) {
        if (emailAddress.isNullOrBlank()) {
            throw BusinessException(CommonErrors.INVALID_DATA, "メールアドレスを入力してください")
        }
        val signupKey = this.authService.createSignupKey(emailAddress)
        val hostname = servletService!!.getHostname(request)
        this.mailSenderService!!.sendCreate1(hostname, signupKey, emailAddress)
    }

    @POST
    @Path("/signup/create2")
    open fun signup2(req: SignupRequest?): LoginResponse {
        if (req == null) {
            throw BusinessException(CommonErrors.INVALID_DATA, "リクエスト情報がありません")
        }
        val signUpInfo = this.authService.signup2(req.key, req.password, req.userName)
        val users = signUpInfo.users ?: throw BusinessException(CommonErrors.LOGIN)
        return this.authService.login(users, signUpInfo.hash)
    }

    @GET
    @Path("/signup/getInfo")
    open fun getInfo(@QueryParam("key") key: String?): AuthSignupEntity? {
        return this.authService.getSignupInfo(key)
    }

    @POST
    @Path("/reset_password/create1")
    open fun resetPassword1(
        @QueryParam("emailAddress") emailAddress: String?,
        @Context request: HttpServletRequest
    ) {
        if (emailAddress.isNullOrBlank()) {
            throw BusinessException(CommonErrors.INVALID_DATA, "メールアドレスを入力してください")
        }
        val hostname = this.servletService!!.getHostname(request)
        val resetKey = this.authService.createResetPasswordKey(emailAddress)
        this.mailSenderService!!.sendResetPassword(hostname, resetKey, emailAddress)
    }

    @POST
    @Path("/reset_password/create2")
    open fun resetPassword2(req: ResetPasswordRequest?) {
        if (req == null) {
            throw BusinessException(CommonErrors.INVALID_DATA, "リクエスト情報がありません")
        }
        this.authService.resetPassword(req.key, req.password)
    }

    @GET
    @Path("/reset_password/getInfo")
    open fun getResetPasswordInfo(@QueryParam("key") key: String?): AuthResetPasswordEntity? {
        return this.authService.resetPasswordGet(key)
    }

    @POST
    @Path("/auto_login")
    open fun autoPassword(
        @QueryParam("userId") userId: Int,
        @QueryParam("passwordHash") passwordHash: String?
    ): LoginResponse {
        val users = this.authService.selectLoginUserById(userId)
            ?: throw BusinessException(CommonErrors.LOGIN)
        return this.authService.login(users, passwordHash)
    }
}
