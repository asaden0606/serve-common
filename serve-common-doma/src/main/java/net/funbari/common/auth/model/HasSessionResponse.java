package net.funbari.common.auth.model;

import java.time.LocalDateTime;

public class HasSessionResponse {
	private LocalDateTime expireDate;
	boolean isLogin;

	public boolean isLogin() {
		return isLogin;
	}

	public void setLogin(boolean isLogin) {
		this.isLogin = isLogin;
	}

	public LocalDateTime getExpireDate() {
		return expireDate;
	}

	public void setExpireDate(LocalDateTime expireDate) {
		this.expireDate = expireDate;
	}

}