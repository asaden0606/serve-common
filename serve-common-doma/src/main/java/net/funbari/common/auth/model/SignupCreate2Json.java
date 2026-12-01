package net.funbari.common.auth.model;

import java.time.LocalDateTime;

import net.funbari.common.doma.entity.auth.AuthUserEntity;

public class SignupCreate2Json {
	private AuthUserEntity users;
	private LocalDateTime expireDate;
	private String hash;

	public String getHash() {
		return hash;
	}
	public void setHash(String hash) {
		this.hash = hash;
	}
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
}
