package net.funbari.common.doma.dao.auth

import net.funbari.common.doma.entity.auth.AuthResetPasswordEntity
import net.funbari.common.doma.entity.auth.AuthSignupEntity
import net.funbari.common.doma.entity.auth.AuthUserEntity
import net.funbari.common.doma.spec.auth.AdminUserListSpec
import org.seasar.doma.Dao
import org.seasar.doma.Delete
import org.seasar.doma.Insert
import org.seasar.doma.Select
import org.seasar.doma.Update

@Dao
interface AuthDao {
    // Usersここから
    @Select
    fun selectAllUsers(): List<AdminUserListSpec>

    @Select
    fun selectByUserId(userId: Int?): AuthUserEntity?

    @Select
    fun selectLoginUserByEmail(email: String?): AuthUserEntity?

    @Select
    fun countEmailFromUser(email: String?): Int

    @Select
    fun selectLoginUserById(userId: Int): AuthUserEntity?

    @Insert
    fun insert(users: AuthUserEntity): Int

    @Update(include = ["userName", "email"])
    fun updateBasic(users: AuthUserEntity): Int

    @Update(include = ["isAdmin"])
    fun updateIsAdmin(users: AuthUserEntity): Int

    @Update(include = ["passwordHash"])
    fun updatePassword(users: AuthUserEntity): Int

    @Delete
    fun deleteUser(users: AuthUserEntity): Int

    // Signupここから
    @Select
    fun selectSignupById(key: String?): AuthSignupEntity?

    @Insert
    fun insertSignup(entity: AuthSignupEntity): Int

    @Update(include = ["enabled"])
    fun updateDisableSignup(signup: AuthSignupEntity): Int

    @Delete
    fun deleteSignup(users: AuthSignupEntity): Int

    // ResetPassword
    @Select
    fun selectResetPasswordById(key: String?): AuthResetPasswordEntity?

    @Insert
    fun insertResetPassword(entity: AuthResetPasswordEntity): Int

    @Update(include = ["enabled"])
    fun updateDisableReset(signup: AuthResetPasswordEntity): Int

    @Delete
    fun deleteResetPassword(entity: AuthResetPasswordEntity): Int

    // Seq
    @Select
    fun nextUserId(): Int
}
