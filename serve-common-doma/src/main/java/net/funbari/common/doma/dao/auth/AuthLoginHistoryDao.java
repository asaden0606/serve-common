package net.funbari.common.doma.dao.auth;

import org.seasar.doma.Dao;
import org.seasar.doma.Delete;
import org.seasar.doma.Insert;
import org.seasar.doma.Select;
import org.seasar.doma.Update;

import net.funbari.common.doma.entity.auth.AuthLoginHistoryEntity;

@Dao
public interface AuthLoginHistoryDao {
		
	@Select
	AuthLoginHistoryEntity selectBySessionId(String sessionId);
	
	@Insert
	int insert(AuthLoginHistoryEntity entity);

	@Update(include= {"logoutDate"})
	int updateLogoutDate(AuthLoginHistoryEntity entity);
	
	@Delete
	int delete(AuthLoginHistoryEntity entity);
}

