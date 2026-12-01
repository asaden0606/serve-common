package net.funbari.common.doma.dao.bbs;

import java.util.List;

import org.seasar.doma.Dao;
import org.seasar.doma.Delete;
import org.seasar.doma.Insert;
import org.seasar.doma.Select;
import org.seasar.doma.Update;
import net.funbari.common.doma.entity.bbs.BBSResponseEntity;
import net.funbari.common.doma.spec.bbs.BBSResponseDetailSpec;

@Dao
public interface BBSResponseDao {
	@Select
	List<BBSResponseDetailSpec> selectResponses(int threadId);


	@Select
	int nextResponseNo(int threadId);

	@Select
	BBSResponseEntity selectById(int threadId,int responseNo);

	@Insert
	int insert(BBSResponseEntity response);

	@Update(include = {"text","attachFile1","attachFile2","attachFile3"})
	int update(BBSResponseEntity response);

	@Update(sqlFile = true)
	int updateResNum(int threadId);
	
	@Delete
	int delete(BBSResponseEntity response);
}
