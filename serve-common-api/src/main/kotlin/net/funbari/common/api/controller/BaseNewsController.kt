package net.funbari.common.api.controller

import jakarta.servlet.http.HttpServletRequest
import jakarta.ws.rs.Consumes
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
import net.funbari.common.constant.CommonErrors
import net.funbari.common.exceptions.BusinessException
import net.funbari.common.news.model.NewsArticleResponse
import net.funbari.common.news.model.NewsTopResponse
import net.funbari.common.news.service.NewsService

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@VoidTo200
@Transactional
@LoginGuard
abstract class BaseNewsController protected constructor(
    @JvmField protected val service: NewsService,
    @JvmField protected val servletService: ServletService
) {
    @GET
    @Path("/top")
    open fun getNewsTop(@Context request: HttpServletRequest): NewsTopResponse? {
        val user = this.servletService.getUser(request)
        return service.getNewsTop(user)
    }

    @GET
    @Path("/articles")
    open fun getArticles(
        @QueryParam("cronId") cronId: Int,
        @QueryParam("offset") offset: Int,
        @Context request: HttpServletRequest
    ): NewsArticleResponse? {
        val user = this.servletService.getUser(request)
        return this.service.getArticle(offset, cronId, user)
    }

    @POST
    @Path("/crons/add")
    open fun addCron(
        @QueryParam("cronName") cronName: String?,
        @QueryParam("cronType") cronType: String?,
        @QueryParam("cronVal") cronVal: String?,
        @Context request: HttpServletRequest
    ) {
        val user = this.servletService.getUser(request)
        this.service.addCron(cronName, cronType, cronVal, user)
    }

    @POST
    @Path("/crons/delete")
    open fun deleteCron(
        @QueryParam("cronId") cronId: Int,
        @Context request: HttpServletRequest
    ) {
        val cron = service.getDetailCron(cronId)
            ?: throw BusinessException(CommonErrors.OBJECT_NOT_FOUND, "Newsクローン")
        this.servletService.requireOwnerOrAdmin(request, cron.userId, "Newsクローン削除権限がありません")
        service.deleteCron(cronId)
    }

    @POST
    @Path("/crons/edit")
    open fun editCron(
        @QueryParam("cronId") cronId: Int,
        @QueryParam("cronName") cronName: String?,
        @QueryParam("cronType") cronType: String?,
        @QueryParam("cronVal") cronVal: String?,
        @Context request: HttpServletRequest
    ) {
        val cron = service.getDetailCron(cronId)
            ?: throw BusinessException(CommonErrors.OBJECT_NOT_FOUND, "Newsクローン")
        val user = this.servletService.requireOwnerOrAdmin(request, cron.userId, "Newsクローン編集権限がありません")
        val userId = user.userId ?: throw BusinessException(CommonErrors.OBJECT_NOT_FOUND, "ユーザー")
        this.service.editCron(cronId, cronName, cronType, cronVal, userId)
    }

    @POST
    @Path("/favorite/add")
    open fun addFavorite(
        @QueryParam("source") source: String?,
        @Context request: HttpServletRequest
    ) {
        val user = this.servletService.getUser(request)
        service.addFavorite(source, user)
    }

    @POST
    @Path("/favorite/delete")
    open fun deleteFavorite(
        @QueryParam("source") source: String?,
        @Context request: HttpServletRequest
    ) {
        val user = this.servletService.getUser(request)
        service.deleteFavorite(source, user)
    }
}
