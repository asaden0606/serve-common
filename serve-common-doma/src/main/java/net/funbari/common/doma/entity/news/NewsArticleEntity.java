package net.funbari.common.doma.entity.news;

import java.time.LocalDateTime;

import org.seasar.doma.Column;
import org.seasar.doma.Entity;
import org.seasar.doma.Id;
import org.seasar.doma.Table;

@Entity
@Table(name="news_article")
public class NewsArticleEntity {
	@Id()
	@Column(name="news_cron_id")
	private Integer newsCronId;

	@Id()
	@Column(name="url")
	private String url;

	@Column(name="urltoimage")
	private String urlToImage;


	@Column(name="description")
	private String description;


	@Column(name="title")
	private String title;

	@Column(name="publishedat")
	private LocalDateTime publishedAt;


	@Column(name="source")
	private String source;

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getUrlToImage() {
		return urlToImage;
	}

	public void setUrlToImage(String urlToImage) {
		this.urlToImage = urlToImage;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public LocalDateTime getPublishedAt() {
		return publishedAt;
	}

	public void setPublishedAt(LocalDateTime publishedAt) {
		this.publishedAt = publishedAt;
	}

	public Integer getNewsCronId() {
		return newsCronId;
	}

	public void setNewsCronId(Integer newsCronId) {
		this.newsCronId = newsCronId;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

}
