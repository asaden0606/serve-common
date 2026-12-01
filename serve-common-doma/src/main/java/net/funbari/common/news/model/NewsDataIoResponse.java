package net.funbari.common.news.model;

public class NewsDataIoResponse {
	private String status;
	private int totalResults;
	private NewsDataIoArticle[] results;
	private String nextPage;

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public int getTotalResults() {
		return totalResults;
	}

	public void setTotalResults(int totalResults) {
		this.totalResults = totalResults;
	}

	public NewsDataIoArticle[] getResults() {
		return results;
	}

	public void setResults(NewsDataIoArticle[] results) {
		this.results = results;
	}

	public String getNextPage() {
		return nextPage;
	}

	public void setNextPage(String nextPage) {
		this.nextPage = nextPage;
	}
}

