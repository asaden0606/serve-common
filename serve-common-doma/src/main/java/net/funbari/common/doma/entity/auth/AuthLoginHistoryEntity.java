package net.funbari.common.doma.entity.auth;

import java.time.LocalDateTime;

import org.seasar.doma.Column;
import org.seasar.doma.Entity;
import org.seasar.doma.Id;
import org.seasar.doma.Table;

@Table(name = "auth_login_history")
@Entity
public class AuthLoginHistoryEntity {	
	@Id
    @Column(name = "session_id")
	private String sessionId;
	
	@Column(name = "ip_addr")
	private String ipAddr;
    
	@Column(name = "user_id")
	private Integer userId;
	
	@Column(name = "login_date")
	private LocalDateTime loginDate;
	
	@Column(name = "logout_date")
	private LocalDateTime logoutDate;

	public String getSessionId() {
		return sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getIpAddr() {
		return ipAddr;
	}

	public void setIpAddr(String ipAddr) {
		this.ipAddr = ipAddr;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public LocalDateTime getLoginDate() {
		return loginDate;
	}

	public void setLoginDate(LocalDateTime loginDate) {
		this.loginDate = loginDate;
	}

	public LocalDateTime getLogoutDate() {
		return logoutDate;
	}

	public void setLogoutDate(LocalDateTime logoutDate) {
		this.logoutDate = logoutDate;
	}
}

