package net.funbari.common.news.model

open class NewsDataIoResponse {
    open var status: String? = null
    open var totalResults: Int = 0
    open var results: Array<NewsDataIoArticle>? = null
    open var nextPage: String? = null
}
