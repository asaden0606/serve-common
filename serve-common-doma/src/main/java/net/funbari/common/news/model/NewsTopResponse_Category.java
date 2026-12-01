package net.funbari.common.news.model;

import java.util.ArrayList;
import java.util.List;

import net.funbari.common.doma.entity.news.NewsArticleEntity;
import net.funbari.common.doma.spec.news.NewsCronSpec;

public class NewsTopResponse_Category extends NewsCronSpec {
    private List<NewsArticleEntity> articles = new ArrayList<>();

	public List<NewsArticleEntity> getArticles() {
		return articles;
	}

	public void setArticles(List<NewsArticleEntity> articles) {
		this.articles = articles;
	}
}