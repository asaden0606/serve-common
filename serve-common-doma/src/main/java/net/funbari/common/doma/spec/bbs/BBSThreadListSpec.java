package net.funbari.common.doma.spec.bbs;

import java.time.LocalDateTime;

import org.seasar.doma.Column;
import org.seasar.doma.Entity;
import org.seasar.doma.Id;

@Entity
public class BBSThreadListSpec {
	@Id
	@Column(name = "thread_id")
	private Integer threadId;

	@Column(name = "request_kind")
	private String requestKind;

	@Column(name = "title")
	private String title;

	@Column(name = "status")
	private String status;

	@Column(name = "res_num")
	private Integer resNum;

	@Column(name = "user_name")
	private String userName;

	@Column(name = "update_time")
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
