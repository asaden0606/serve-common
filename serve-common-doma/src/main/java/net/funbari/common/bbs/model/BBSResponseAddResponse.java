package net.funbari.common.bbs.model;

import java.time.LocalDateTime;

public class BBSResponseAddResponse {
	private Integer responseNo;
	private String text;
	private LocalDateTime createTime;
	private Integer postUserId;
	private String userName;
	private String attachFile1;
	private String attachFile2;
	private String attachFile3;


	public Integer getPostUserId() {
		return postUserId;
	}
	public void setPostUserId(Integer postUserId) {
		this.postUserId = postUserId;
	}
	public Integer getResponseNo() {
		return responseNo;
	}
	public void setResponseNo(Integer responseNo) {
		this.responseNo = responseNo;
	}
	public String getText() {
		return text;
	}
	public void setText(String text) {
		this.text = text;
	}


	public LocalDateTime getCreateTime() {
		return createTime;
	}
	public void setCreateTime(LocalDateTime createTime) {
		this.createTime = createTime;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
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
	public String getAttachFile3() {
		return attachFile3;
	}
	public void setAttachFile3(String attachFile3) {
		this.attachFile3 = attachFile3;
	}
}


