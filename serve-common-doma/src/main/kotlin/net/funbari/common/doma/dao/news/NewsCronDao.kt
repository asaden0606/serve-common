package net.funbari.common.doma.dao.news

import net.funbari.common.doma.entity.news.NewsCronEntity
import org.seasar.doma.Dao
import org.seasar.doma.Delete
import org.seasar.doma.Insert
import org.seasar.doma.Select
import org.seasar.doma.Update

@Dao
interface NewsCronDao {
    @Select
    fun selectById(newsCronId: Int): NewsCronEntity?

    @Select
    fun nextId(): Int

    @Insert
    fun insert(entity: NewsCronEntity): Int

    @Update
    fun update(entity: NewsCronEntity): Int

    @Delete
    fun delete(entity: NewsCronEntity): Int
}
