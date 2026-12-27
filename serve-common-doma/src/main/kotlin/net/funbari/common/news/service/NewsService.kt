package net.funbari.common.news.service

import net.funbari.common.constant.CommonErrors
import net.funbari.common.doma.dao.news.NewsCronDao
import net.funbari.common.doma.dao.news.NewsDao
import net.funbari.common.doma.dao.news.NewsFavoriteDao
import net.funbari.common.doma.entity.auth.AuthUserEntity
import net.funbari.common.doma.entity.news.NewsCronEntity
import net.funbari.common.doma.entity.news.NewsFavoriteEntity
import net.funbari.common.exceptions.BusinessException
import net.funbari.common.news.model.NewsArticleResponse
import net.funbari.common.news.model.NewsTopResponse
import net.funbari.common.news.model.NewsTopResponse_Category
import org.seasar.doma.jdbc.Config
import org.seasar.doma.jdbc.SelectOptions

open class NewsService(
    private val dao: NewsDao,
    private val cronDao: NewsCronDao,
    private val favoriteDao: NewsFavoriteDao,
) {
    constructor(domaConfig: Config) : this(
        createDao(domaConfig, "net.funbari.common.doma.dao.news.NewsDaoImpl", NewsDao::class.java),
        createDao(domaConfig, "net.funbari.common.doma.dao.news.NewsCronDaoImpl", NewsCronDao::class.java),
        createDao(domaConfig, "net.funbari.common.doma.dao.news.NewsFavoriteDaoImpl", NewsFavoriteDao::class.java),
    )

    open fun getArticle(offset: Int, cronId: Int, user: AuthUserEntity?): NewsArticleResponse {
        val options = SelectOptions.get()
        options.limit(20)
        options.offset(offset)

        val result = NewsArticleResponse()
        if (cronId == -1) {
            val userId = user?.userId ?: 0
            result.articles = dao.selectFavoriteArticles(userId, options).toMutableList()
        } else {
            result.articles = dao.selectArticles(cronId, options).toMutableList()
        }

        return result
    }

    protected open fun topCategory(): NewsTopResponse_Category {
        val options = SelectOptions.get()
        options.limit(20)
        options.offset(0)
        val result = NewsTopResponse_Category()
        result.newsCronId = -2
        result.cronName = "全て"
        result.max = 9999
        result.articles = dao.selectArticles(-2, options).toMutableList()
        return result
    }

    protected open fun favoriteCategory(): NewsTopResponse_Category {
        val result = NewsTopResponse_Category()
        result.newsCronId = -1
        result.cronName = "お気に入り"
        result.max = 9999
        return result
    }

    open fun getNewsTop(user: AuthUserEntity?): NewsTopResponse {
        val options = SelectOptions.get()
        options.limit(20)
        options.offset(0)

        val result = NewsTopResponse()
        val userId = user?.userId ?: 0
        result.favorites = dao.selectFavorites(userId).toMutableList()
        result.add(topCategory())
        result.add(favoriteCategory())

        var i = 0
        for (newsCron in dao.selectNewsCron()) {
            val addCron = NewsTopResponse_Category()
            addCron.newsCronId = newsCron.newsCronId
            addCron.cronName = newsCron.cronName
            addCron.cronType = newsCron.cronType
            addCron.cronVal = newsCron.cronVal
            addCron.userId = newsCron.userId
            addCron.max = newsCron.max
            result.add(addCron)

            if (i == 0) {
                addCron.articles = dao.selectArticles(newsCron.newsCronId ?: 0, options).toMutableList()
            }
            i++
        }

        return result
    }

    open fun addCron(cronName: String?, cronType: String?, cronVal: String?, user: AuthUserEntity?) {
        if (user == null) {
            throw BusinessException(CommonErrors.INVALID_DATA, "user")
        }
        val addCron = NewsCronEntity()
        addCron.newsCronId = cronDao.nextId()
        addCron.cronName = cronName ?: ""
        addCron.cronType = cronType ?: ""
        addCron.cronVal = cronVal ?: ""
        addCron.userId = user.userId ?: 0

        if (cronDao.insert(addCron) != 1) {
            throw BusinessException(CommonErrors.SQL_INSERT, "Newsクローン")
        }
    }

    open fun deleteCron(cronId: Int) {
        val deleteCron = NewsCronEntity()
        deleteCron.newsCronId = cronId
        cronDao.delete(deleteCron)
    }

    open fun editCron(cronId: Int, cronName: String?, cronType: String?, cronVal: String?, userId: Int) {
        val cron = NewsCronEntity()
        cron.newsCronId = cronId
        cron.cronName = cronName ?: ""
        cron.cronType = cronType ?: ""
        cron.cronVal = cronVal ?: ""
        cron.userId = userId

        if (cronDao.update(cron) == 0) {
            throw BusinessException(CommonErrors.SQL_UPDATE, "Newsクローン")
        }
    }

    open fun addFavorite(source: String?, user: AuthUserEntity?) {
        if (user == null || source == null) {
            throw BusinessException(CommonErrors.INVALID_DATA, "user or source")
        }
        val addFavorite = NewsFavoriteEntity()
        addFavorite.userId = user.userId ?: 0
        addFavorite.source = source
        if (this.favoriteDao.insert(addFavorite) != 1) {
            throw BusinessException(CommonErrors.SQL_INSERT, "お気に入り")
        }
    }

    open fun deleteFavorite(source: String?, user: AuthUserEntity?) {
        if (user == null || source == null) {
            throw BusinessException(CommonErrors.INVALID_DATA, "user or source")
        }
        val deleteFavorite = NewsFavoriteEntity()
        deleteFavorite.userId = user.userId ?: 0
        deleteFavorite.source = source
        if (this.favoriteDao.delete(deleteFavorite) != 1) {
            throw BusinessException(CommonErrors.SQL_DELETE, "お気に入り")
        }
    }

    open fun getDetailCron(newsCronId: Int): NewsCronEntity? =
        cronDao.selectById(newsCronId)

    companion object {
        private fun <T> createDao(domaConfig: Config, implClassName: String, expectedType: Class<T>): T {
            val implClass = Class.forName(implClassName)
            val instance = implClass.getConstructor(Config::class.java).newInstance(domaConfig)
            return expectedType.cast(instance)
        }
    }
}
