package net.funbari.common.news.service;

import java.util.Objects;

import org.seasar.doma.jdbc.Config;
import org.seasar.doma.jdbc.SelectOptions;

import net.funbari.common.constant.CommonErrors;
import net.funbari.common.doma.dao.news.NewsCronDao;
import net.funbari.common.doma.dao.news.NewsCronDaoImpl;
import net.funbari.common.doma.dao.news.NewsDao;
import net.funbari.common.doma.dao.news.NewsDaoImpl;
import net.funbari.common.doma.dao.news.NewsFavoriteDao;
import net.funbari.common.doma.dao.news.NewsFavoriteDaoImpl;
import net.funbari.common.doma.entity.auth.AuthUserEntity;
import net.funbari.common.doma.entity.news.NewsCronEntity;
import net.funbari.common.doma.entity.news.NewsFavoriteEntity;
import net.funbari.common.exceptions.BusinessException;
import net.funbari.common.news.model.NewsArticleResponse;
import net.funbari.common.news.model.NewsTopResponse;
import net.funbari.common.news.model.NewsTopResponse_Category;

public class NewsService {
    private final NewsDao dao;
    private final NewsCronDao cronDao;
    private final NewsFavoriteDao favoriteDao;

    public NewsService(Config domaConfig) {
        this(
                new NewsDaoImpl(Objects.requireNonNull(domaConfig, "domaConfig must not be null")),
                new NewsCronDaoImpl(domaConfig),
                new NewsFavoriteDaoImpl(domaConfig));
    }

    public NewsService(NewsDao dao, NewsCronDao cronDao, NewsFavoriteDao favoriteDao) {
        this.dao = Objects.requireNonNull(dao, "dao must not be null");
        this.cronDao = Objects.requireNonNull(cronDao, "cronDao must not be null");
        this.favoriteDao = Objects.requireNonNull(favoriteDao, "favoriteDao must not be null");
    }

    public NewsArticleResponse getArticle(int offset, int cronId, AuthUserEntity user) {
        var options = SelectOptions.get();
        options.limit(20);
        options.offset(offset);

        var result = new NewsArticleResponse();
        if (cronId == -1) {
            var userId = user != null ? user.getUserId() : 0;
            result.setArticles(dao.selectFavoriteArticles(userId, options));
        } else {
            result.setArticles(dao.selectArticles(cronId, options));
        }

        return result;
    }

    protected NewsTopResponse_Category topCategory() {
        var options = SelectOptions.get();
        options.limit(20);
        options.offset(0);
        var result = new NewsTopResponse_Category();
        result.setNewsCronId(-2);
        result.setCronName("全て");
        result.setMax(9999);
        result.setArticles(dao.selectArticles(-2, options));
        return result;
    }

    protected NewsTopResponse_Category favoriteCategory() {
        var result = new NewsTopResponse_Category();
        result.setNewsCronId(-1);
        result.setCronName("お気に入り");
        result.setMax(9999);
        return result;
    }

    public NewsTopResponse getNewsTop(AuthUserEntity user) {
        var options = SelectOptions.get();
        options.limit(20);
        options.offset(0);

        var result = new NewsTopResponse();
        var userId = user != null ? user.getUserId() : 0;
        result.setFavorites(dao.selectFavorites(userId));
        result.add(topCategory());
        result.add(favoriteCategory());

        var i = 0;
        for (var newsCron : dao.selectNewsCron()) {
            var addCron = new NewsTopResponse_Category();
            addCron.setNewsCronId(newsCron.getNewsCronId());
            addCron.setCronName(newsCron.getCronName());
            addCron.setCronType(newsCron.getCronType());
            addCron.setCronVal(newsCron.getCronVal());
            addCron.setUserId(newsCron.getUserId());
            addCron.setMax(newsCron.getMax());
            result.add(addCron);

            if (i == 0) {
                addCron.setArticles(dao.selectArticles(newsCron.getNewsCronId(), options));
            }
            i++;
        }

        return result;
    }

    public void addCron(String cronName, String cronType, String cronVal, AuthUserEntity user) {
        if (user == null) {
            throw new BusinessException(CommonErrors.INVALID_DATA, "user");
        }
        var addCron = new NewsCronEntity();
        addCron.setNewsCronId(cronDao.nextId());
        addCron.setCronName(cronName);
        addCron.setCronType(cronType);
        addCron.setCronVal(cronVal);
        addCron.setUserId(user.getUserId());

        if (cronDao.insert(addCron) != 1) {
            throw new BusinessException(CommonErrors.SQL_INSERT, "Newsクローン");
        }
    }

    public void deleteCron(int cronId) {
        var deleteCron = new NewsCronEntity();
        deleteCron.setNewsCronId(cronId);
        cronDao.delete(deleteCron);
    }

    public void editCron(int cronId, String cronName, String cronType, String cronVal, int userId) {
        var cron = new NewsCronEntity();
        cron.setNewsCronId(cronId);
        cron.setCronName(cronName);
        cron.setCronType(cronType);
        cron.setCronVal(cronVal);
        cron.setUserId(userId);

        if (cronDao.update(cron) == 0) {
            throw new BusinessException(CommonErrors.SQL_UPDATE, "Newsクローン");
        }
    }

    public void addFavorite(String source, AuthUserEntity user) {
        if (user == null || source == null) {
            throw new BusinessException(CommonErrors.INVALID_DATA, "user or source");
        }
        var addFavorite = new NewsFavoriteEntity();
        addFavorite.setUserId(user.getUserId());
        addFavorite.setSource(source);
        if (this.favoriteDao.insert(addFavorite) != 1) {
            throw new BusinessException(CommonErrors.SQL_INSERT, "お気に入り");
        }
    }

    public void deleteFavorite(String source, AuthUserEntity user) {
        if (user == null || source == null) {
            throw new BusinessException(CommonErrors.INVALID_DATA, "user or source");
        }
        var deleteFavorite = new NewsFavoriteEntity();
        deleteFavorite.setUserId(user.getUserId());
        deleteFavorite.setSource(source);
        if (this.favoriteDao.delete(deleteFavorite) != 1) {
            throw new BusinessException(CommonErrors.SQL_DELETE, "お気に入り");
        }
    }

    public NewsCronEntity getDetailCron(int newsCronId) {
        return cronDao.selectById(newsCronId);
    }
}
