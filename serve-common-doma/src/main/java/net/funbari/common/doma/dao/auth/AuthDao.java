package net.funbari.common.doma.dao.auth;

import java.util.List;

import org.seasar.doma.Dao;
import org.seasar.doma.Delete;
import org.seasar.doma.Insert;
import org.seasar.doma.Select;
import org.seasar.doma.Update;

import net.funbari.common.doma.entity.auth.AuthResetPasswordEntity;
import net.funbari.common.doma.entity.auth.AuthSignupEntity;
import net.funbari.common.doma.entity.auth.AuthUserEntity;
import net.funbari.common.doma.spec.auth.AdminUserListSpec;

@Dao
public interface AuthDao {
	//Usersここから
    @Select
    List<AdminUserListSpec> selectAllUsers();

    @Select
    AuthUserEntity selectByUserId(Integer userId);

    @Select
    AuthUserEntity selectLoginUserByEmail(String email);
    
    
    @Select
    int countEmailFromUser(String email);

    
    @Select
    AuthUserEntity selectLoginUserById(int userId);
               
    @Insert
    int insert(AuthUserEntity users);
    
    @Update(include = { "userName","email" })
    int updateBasic(AuthUserEntity users);

    @Update(include = { "isAdmin" })
    int updateIsAdmin(AuthUserEntity users);
    
    @Update(include = {"remaingTime"})
    int updateRemaingTime(AuthUserEntity users);


    @Update(include = { "passwordHash" })
    int updatePassword(AuthUserEntity users);
    
    
    @Delete
    int deleteUser(AuthUserEntity users);
    
    
    //Signupここから  
    @Select
    AuthSignupEntity selectSignupById(String key);      
    
	@Insert()
	int insertSignup(AuthSignupEntity entity);
	

    @Update( include ="enabled")
	int updateDisableSignup(AuthSignupEntity signup);
    
    
    @Delete
    int deleteSignup(AuthSignupEntity users);
    
    
    //ResetPassword
    @Select
    AuthResetPasswordEntity selectResetPasswordById(String key);
    


	@Insert()
	int insertResetPassword(AuthResetPasswordEntity entity);
    
    @Update( include ="enabled")
    int updateDisableReset(AuthResetPasswordEntity signup);
    
    
    @Delete
    int deleteResetPassword(AuthResetPasswordEntity entity);
        
    //Seq   
    @Select
    int nextUserId();
}
