package net.funbari.common.doma.dao.bbs

import net.funbari.common.doma.entity.bbs.BBSThreadEntity
import net.funbari.common.doma.spec.bbs.BBSThreadDetailSpec
import net.funbari.common.doma.spec.bbs.BBSThreadListSpec
import org.seasar.doma.Dao
import org.seasar.doma.Delete
import org.seasar.doma.Insert
import org.seasar.doma.Select
import org.seasar.doma.Update

@Dao
interface BBSThreadDao {
    @Select
    fun selectThreads(kind: String?, status: String?): List<BBSThreadListSpec>

    @Select
    fun selectDetail(threadId: Int?): BBSThreadDetailSpec?

    @Select
    fun nextId(): Int

    @Select
    fun selectById(threadId: Int): BBSThreadEntity?

    @Insert
    fun insert(thread: BBSThreadEntity): Int

    @Update(include = ["title", "status", "requestKind", "updateTime"])
    fun updateHeader(thread: BBSThreadEntity): Int

    @Update(include = ["text", "attachFile1", "attachFile2", "attachFile3", "updateTime"])
    fun updateBody(thread: BBSThreadEntity): Int

    @Delete
    fun delete(thread: BBSThreadEntity): Int
}
