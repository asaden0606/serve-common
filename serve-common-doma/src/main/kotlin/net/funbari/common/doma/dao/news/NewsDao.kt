package net.funbari.common.doma.dao.news

import net.funbari.common.doma.entity.news.NewsArticleEntity
import net.funbari.common.doma.spec.news.NewsCronSpec
import org.seasar.doma.Dao
import org.seasar.doma.Delete
import org.seasar.doma.Insert
import org.seasar.doma.Select
import org.seasar.doma.Update
import org.seasar.doma.jdbc.SelectOptions

@Dao
interface NewsDao {
    @Select
    fun selectFavorites(userId: Int): List<String>

    @Select
    fun selectNewsCron(): List<NewsCronSpec>

    // 以下Article系
    @Select
    fun selectFavoriteArticles(userId: Int, option: SelectOptions): List<NewsArticleEntity>

    @Select
    fun selectArticles(newsCronId: Int, option: SelectOptions): List<NewsArticleEntity>

    @Select
    fun selectArtcleById(newsCronId: Int, url: String?): NewsArticleEntity?

    @Insert
    fun insertArticle(news: NewsArticleEntity): Int

    @Update
    fun updateArticle(news: NewsArticleEntity): Int

    @Delete(sqlFile = true)
    fun deleteOldNews(): Int

    @Delete
    fun deleteArticle(news: NewsArticleEntity): Int
}
