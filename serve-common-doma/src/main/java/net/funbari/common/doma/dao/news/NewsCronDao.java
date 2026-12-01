package net.funbari.common.doma.dao.news;

import org.seasar.doma.Dao;
import org.seasar.doma.Delete;
import org.seasar.doma.Insert;
import org.seasar.doma.Select;
import org.seasar.doma.Update;
import net.funbari.common.doma.entity.news.NewsCronEntity;

@Dao
public interface NewsCronDao {
	@Select()
	NewsCronEntity selectById(int newsCronId);
	
	
	@Select()
	int nextId();
		
	@Insert()
	int insert(NewsCronEntity entity);

	@Update()
	int update(NewsCronEntity entity);

	@Delete()
	int delete(NewsCronEntity entity);
}
