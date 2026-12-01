package net.funbari.common.doma.dao.news;

import java.util.List;

import org.seasar.doma.Dao;
import org.seasar.doma.Delete;
import org.seasar.doma.Insert;
import org.seasar.doma.Select;
import org.seasar.doma.Update;
import org.seasar.doma.jdbc.SelectOptions;

import net.funbari.common.doma.entity.news.NewsArticleEntity;
import net.funbari.common.doma.spec.news.NewsCronSpec;

@Dao
public interface NewsDao {


    @Select
    List<String> selectFavorites(int userId);

    @Select
    List<NewsCronSpec> selectNewsCron();
	
    
    //以下Article系
    @Select()
    List<NewsArticleEntity> selectFavoriteArticles(int userId,SelectOptions option);

    @Select()
    List<NewsArticleEntity> selectArticles(int newsCronId,SelectOptions option);
    
    @Select()
    NewsArticleEntity selectArtcleById(int newsCronId,String url);
    
	
    @Insert()
    int insertArticle(NewsArticleEntity news);

    @Update()
    int updateArticle(NewsArticleEntity news);

    @Delete(sqlFile=true)
    int deleteOldNews();
    
    @Delete()
    int deleteArticle(NewsArticleEntity news);
}