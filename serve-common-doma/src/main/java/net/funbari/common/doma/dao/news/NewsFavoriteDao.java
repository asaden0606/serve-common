package net.funbari.common.doma.dao.news;

import org.seasar.doma.Dao;
import org.seasar.doma.Delete;
import org.seasar.doma.Insert;
import org.seasar.doma.Select;
import org.seasar.doma.Update;
import net.funbari.common.doma.entity.news.NewsFavoriteEntity;

@Dao
public interface NewsFavoriteDao {
	@Select()
	NewsFavoriteEntity selectById(int userId,String source);
	
	
	@Insert()
	int insert(NewsFavoriteEntity favorite);

	@Update()
	int update(NewsFavoriteEntity favorite);

	@Delete()
	int delete(NewsFavoriteEntity favorite);
}
