package net.funbari.common.doma.entity.news;

import org.seasar.doma.Column;
import org.seasar.doma.Entity;
import org.seasar.doma.Id;
import org.seasar.doma.Table;

@Entity
@Table(name = "news_favorite")
public class NewsFavoriteEntity {
	@Id()
	@Column(name="user_id")
	private Integer userId;

	@Id()
	@Column(name ="source")
	private String source;

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

}
