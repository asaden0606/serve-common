package net.funbari.common.doma.dao.bbs;

import java.util.List;

import org.seasar.doma.Dao;
import org.seasar.doma.Delete;
import org.seasar.doma.Insert;
import org.seasar.doma.Select;
import org.seasar.doma.Update;
import net.funbari.common.doma.entity.bbs.BBSThreadEntity;
import net.funbari.common.doma.spec.bbs.BBSThreadDetailSpec;
import net.funbari.common.doma.spec.bbs.BBSThreadListSpec;

@Dao
public interface BBSThreadDao {
	@Select
	List<BBSThreadListSpec> selectThreads(String kind, String status);

	@Select
	BBSThreadDetailSpec selectDetail(Integer threadId);

	@Select
	int nextId();

	@Select
	BBSThreadEntity selectById(int threadId);
	
	
	@Insert
	int insert(BBSThreadEntity thread);


	@Update(include = { "title","status","requestKind","updateTime"})
	int updateHeader(BBSThreadEntity thread);

	@Update(include = {"text","attachFile1","attachFile2","attachFile3","updateTime"})
	int updateBody(BBSThreadEntity thread);
	
	
	@Delete
	int delete(BBSThreadEntity thread);
}
