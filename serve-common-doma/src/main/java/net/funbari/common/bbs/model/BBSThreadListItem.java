package net.funbari.common.bbs.model;

import java.time.LocalDateTime;

public class BBSThreadListItem {
	private Integer threadId;
	private String requestKind;
	private String title;
	private String status;
	private Integer resNum;
	private String userName;
	private LocalDateTime updateTime;

	public Integer getThreadId() {
		return threadId;
	}

	public void setThreadId(Integer threadId) {
		this.threadId = threadId;
	}

	public String getRequestKind() {
		return requestKind;
	}

	public void setRequestKind(String requestKind) {
		this.requestKind = requestKind;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Integer getResNum() {
		return resNum;
	}

	public void setResNum(Integer resNum) {
		this.resNum = resNum;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public LocalDateTime getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(LocalDateTime updateTime) {
		this.updateTime = updateTime;
	}
}
