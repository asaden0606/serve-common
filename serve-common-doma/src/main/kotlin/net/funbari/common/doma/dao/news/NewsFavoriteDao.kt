package net.funbari.common.doma.dao.news

import net.funbari.common.doma.entity.news.NewsFavoriteEntity
import org.seasar.doma.Dao
import org.seasar.doma.Delete
import org.seasar.doma.Insert
import org.seasar.doma.Select
import org.seasar.doma.Update

@Dao
interface NewsFavoriteDao {
    @Select
    fun selectById(userId: Int, source: String?): NewsFavoriteEntity?

    @Insert
    fun insert(favorite: NewsFavoriteEntity): Int

    @Update
    fun update(favorite: NewsFavoriteEntity): Int

    @Delete
    fun delete(favorite: NewsFavoriteEntity): Int
}
