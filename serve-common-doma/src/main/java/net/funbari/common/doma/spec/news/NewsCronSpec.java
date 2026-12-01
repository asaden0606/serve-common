package net.funbari.common.doma.spec.news;

import org.seasar.doma.Column;
import org.seasar.doma.Entity;
import org.seasar.doma.Id;

@Entity
public class NewsCronSpec{
	@Id()
	@Column(name="news_cron_id")
	private Integer newsCronId;

	@Column(name="cron_name")
	private String cronName;

	@Column(name="cron_type")
	private String cronType;

	@Column(name="cron_val")
	private String cronVal;

	@Column(name="user_id")
	private Integer userId;


	@Column(name="max")
	private Integer max;





	public Integer getMax() {
		return max;
	}

	public void setMax(Integer max) {
		this.max = max;
	}

	public Integer getNewsCronId() {
		return newsCronId;
	}

	public void setNewsCronId(Integer newsCronId) {
		this.newsCronId = newsCronId;
	}

	public String getCronName() {
		return cronName;
	}

	public void setCronName(String cronName) {
		this.cronName = cronName;
	}

	public String getCronType() {
		return cronType;
	}

	public void setCronType(String cronType) {
		this.cronType = cronType;
	}

	public String getCronVal() {
		return cronVal;
	}

	public void setCronVal(String cronVal) {
		this.cronVal = cronVal;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}
}
