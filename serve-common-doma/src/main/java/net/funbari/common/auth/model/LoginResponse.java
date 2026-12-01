package net.funbari.common.auth.model;

import java.time.LocalDateTime;

import net.funbari.common.doma.entity.auth.AuthUserEntity;

public class LoginResponse {
	private AuthUserEntity users;
	private LocalDateTime expireDate;
	private String token;

	public AuthUserEntity getUsers() {
		return users;
	}

	public void setUsers(AuthUserEntity users) {
		this.users = users;
	}

	public LocalDateTime getExpireDate() {
		return expireDate;
	}

	public void setExpireDate(LocalDateTime expireDate) {
		this.expireDate = expireDate;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}		
}