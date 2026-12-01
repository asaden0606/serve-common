package net.funbari.common.doma.spec.bbs;

import java.time.LocalDateTime;

import org.seasar.doma.Column;
import org.seasar.doma.Entity;
import org.seasar.doma.Id;

@Entity
public class BBSResponseDetailSpec {
	@Id
	@Column(name = "response_no")
	private Integer responseNo;

	@Column(name = "text")
	private String text;

	@Column(name = "post_user_id")
	private Integer postUserId;

	@Column(name = "create_time")
	private LocalDateTime createTime;

	@Column(name = "user_name")
	private String userName;

	@Column(name = "attach_file1")
	private String attachFile1;

	@Column(name = "attach_file2")
	private String attachFile2;

	@Column(name = "attach_file3")
	private String attachFile3;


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




	public Integer getPostUserId() {
		return postUserId;
	}

	public void setPostUserId(Integer postUserId) {
		this.postUserId = postUserId;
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


}