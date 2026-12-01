package net.funbari.common.bbs.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import net.funbari.common.doma.spec.bbs.BBSResponseDetailSpec;

public class BBSDetailResponse {
    private Integer threadId;   
	private String requestKind;
	private Integer postUserId;
	private String title;
	private String text;
	private String status;
	private String userName;
	private LocalDateTime createTime;
	private String attachFile1;
	private String attachFile2;
	private String attachFile3;
	private List<BBSResponseDetailSpec> responses = new ArrayList<>();


	public String getAttachFile1() {
		return attachFile1;
	}

	public void setAttachFile1(String attachFile1) {
		this.attachFile1 = attachFile1;
	}

	public String getAttachFile2() {
		return attachFile2;
	}

	public void setAttachFile2(String attachFile2) {
		this.attachFile2 = attachFile2;
	}
	
	public List<BBSResponseDetailSpec> getResponses() {
		return responses;
	}

	public void setResponses(List<BBSResponseDetailSpec> responses) {
		this.responses = responses;
	}

	public String getAttachFile3() {
		return attachFile3;
	}

	public void setAttachFile3(String attachFile3) {
		this.attachFile3 = attachFile3;
	}

	public void addResponse(BBSResponseDetailSpec add) {
		this.responses.add(add);
	}

	public LocalDateTime getCreateTime() {
		return createTime;
	}

	public void setCreateTime(LocalDateTime createTime) {
		this.createTime = createTime;
	}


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

	public Integer getPostUserId() {
		return postUserId;
	}

	public void setPostUserId(Integer postUserId) {
		this.postUserId = postUserId;
	}

	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getText() {
		return text;
	}
	public void setText(String text) {
		this.text = text;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
}





