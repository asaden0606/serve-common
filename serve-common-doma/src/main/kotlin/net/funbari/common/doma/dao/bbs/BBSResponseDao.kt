package net.funbari.common.doma.dao.bbs

import net.funbari.common.doma.entity.bbs.BBSResponseEntity
import net.funbari.common.doma.spec.bbs.BBSResponseDetailSpec
import org.seasar.doma.Dao
import org.seasar.doma.Delete
import org.seasar.doma.Insert
import org.seasar.doma.Select
import org.seasar.doma.Update

@Dao
interface BBSResponseDao {
    @Select
    fun selectResponses(threadId: Int): List<BBSResponseDetailSpec>

    @Select
    fun nextResponseNo(threadId: Int): Int

    @Select
    fun selectById(threadId: Int, responseNo: Int): BBSResponseEntity?

    @Insert
    fun insert(response: BBSResponseEntity): Int

    @Update(include = ["text", "attachFile1", "attachFile2", "attachFile3"])
    fun update(response: BBSResponseEntity): Int

    @Update(sqlFile = true)
    fun updateResNum(threadId: Int): Int

    @Delete
    fun delete(response: BBSResponseEntity): Int
}
