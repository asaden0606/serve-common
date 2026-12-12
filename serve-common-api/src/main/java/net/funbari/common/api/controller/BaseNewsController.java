package net.funbari.common.api.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import net.funbari.common.constant.CommonErrors;
import net.funbari.common.exceptions.BusinessException;
import jakarta.ws.rs.core.MediaType;

import net.funbari.common.api.annotation.LoginGuard;
import net.funbari.common.api.annotation.Transactional;
import net.funbari.common.api.annotation.VoidTo200;
import net.funbari.common.api.service.ServletService;
import net.funbari.common.news.model.NewsArticleResponse;
import net.funbari.common.news.model.NewsTopResponse;
import net.funbari.common.news.service.NewsService;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@VoidTo200
@Transactional
@LoginGuard
public abstract class BaseNewsController {
    protected final NewsService service;
    protected final ServletService servletService;

    protected BaseNewsController(NewsService service, ServletService servletService) {
        this.service = service;
        this.servletService = servletService;
    }

    @GET
    @Path("/top")
    public NewsTopResponse getNewsTop(@Context HttpServletRequest request) {
        var user = this.servletService.getUser(request);
        return service.getNewsTop(user);
    }

    @GET
    @Path("/articles")
    public NewsArticleResponse getArticles(
            @QueryParam("cronId") int cronId,
            @QueryParam("offset") int offset,
            @Context HttpServletRequest request) {
        var user = this.servletService.getUser(request);
        return this.service.getArticle(offset, cronId, user);
    }

    @POST
    @Path("/crons/add")
    public void addCron(
            @QueryParam("cronName") String cronName,
            @QueryParam("cronType") String cronType,
            @QueryParam("cronVal") String cronVal,
            @Context HttpServletRequest request) {
        var user = this.servletService.getUser(request);
        this.service.addCron(cronName, cronType, cronVal, user);
    }

    @POST
    @Path("/crons/delete")
    public void deleteCron(
            @QueryParam("cronId") int cronId,
            @Context HttpServletRequest request) {
        var cron = service.getDetailCron(cronId);
        if (cron == null) {
            throw new BusinessException(CommonErrors.OBJECT_NOT_FOUND, "Newsクローン");
        }
        this.servletService.requireOwnerOrAdmin(request, cron.getUserId(), "Newsクローン削除権限がありません");
        service.deleteCron(cronId);
    }

    @POST
    @Path("/crons/edit")
    public void editCron(
            @QueryParam("cronId") int cronId,
            @QueryParam("cronName") String cronName,
            @QueryParam("cronType") String cronType,
            @QueryParam("cronVal") String cronVal,
            @Context HttpServletRequest request) {
        var cron = service.getDetailCron(cronId);
        if (cron == null) {
            throw new BusinessException(CommonErrors.OBJECT_NOT_FOUND, "Newsクローン");
        }
        var user = this.servletService.requireOwnerOrAdmin(request, cron.getUserId(), "Newsクローン編集権限がありません");
        this.service.editCron(cronId, cronName, cronType, cronVal, user.getUserId());
    }

    @POST
    @Path("/favorite/add")
    public void addFavorite(
            @QueryParam("source") String source,
            @Context HttpServletRequest request) {
        var user = this.servletService.getUser(request);
        service.addFavorite(source, user);
    }

    @POST
    @Path("/favorite/delete")
    public void deleteFavorite(
            @QueryParam("source") String source,
            @Context HttpServletRequest request) {
        var user = this.servletService.getUser(request);
        service.deleteFavorite(source, user);
    }
}
