package net.funbari.common.doma.entity.bbs;

import java.time.LocalDateTime;

import org.seasar.doma.Column;
import org.seasar.doma.Entity;
import org.seasar.doma.Id;
import org.seasar.doma.Table;

@Table(name = "bbs_thread")
@Entity
public class BBSThreadEntity {
	@Id
    @Column(name = "thread_id")
    private Integer threadId;

	@Column(name = "request_kind")
	private String requestKind;

	@Column(name ="post_user_id")
	private Integer postUserId;

	@Column(name ="title")
	private String title;

	@Column(name ="text")
	private String text;

	@Column(name ="status")
	private String status;

	@Column(name = "create_time")
	private LocalDateTime createTime;

	@Column(name = "res_num")
	private Integer resNum;


	@Column(name = "attach_file1")
	private String attachFile1;

	@Column(name = "attach_file2")
	private String attachFile2;

	@Column(name = "attach_file3")
	private String attachFile3;

	@Column(name = "last_user_id")
	private Integer lastUserId;
	
	@Column(name = "update_time")
	private LocalDateTime updateTime;
	
	
	


	public LocalDateTime getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(LocalDateTime updateTime) {
		this.updateTime = updateTime;
	}

	public Integer getLastUserId() {
		return lastUserId;
	}

	public void setLastUserId(Integer lastUserId) {
		this.lastUserId = lastUserId;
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

	public Integer getResNum() {
		return resNum;
	}

	public void setResNum(Integer resNum) {
		this.resNum = resNum;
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

	public Integer getThreadId() {
		return threadId;
	}

	public void setThreadId(Integer threadId) {
		this.threadId = threadId;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDateTime getCreateTime() {
		return createTime;
	}

	public void setCreateTime(LocalDateTime createTime) {
		this.createTime = createTime;
	}
}