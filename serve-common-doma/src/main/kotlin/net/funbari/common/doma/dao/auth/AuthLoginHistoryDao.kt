package net.funbari.common.doma.dao.auth

import net.funbari.common.doma.entity.auth.AuthLoginHistoryEntity
import org.seasar.doma.Dao
import org.seasar.doma.Delete
import org.seasar.doma.Insert
import org.seasar.doma.Select
import org.seasar.doma.Update

@Dao
interface AuthLoginHistoryDao {
    @Select
    fun selectBySessionId(sessionId: String?): AuthLoginHistoryEntity?

    @Insert
    fun insert(entity: AuthLoginHistoryEntity): Int

    @Update(include = ["logoutDate"])
    fun updateLogoutDate(entity: AuthLoginHistoryEntity): Int

    @Delete
    fun delete(entity: AuthLoginHistoryEntity): Int
}
