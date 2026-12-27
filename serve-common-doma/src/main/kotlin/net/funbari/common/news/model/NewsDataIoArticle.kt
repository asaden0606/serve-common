package net.funbari.common.news.model

open class NewsDataIoArticle {
    open var article_id: String? = null
    open var title: String? = null
    open var link: String? = null
    open var description: String? = null
    open var content: String? = null
    open var pubDate: String? = null
    open var pubDateTZ: String? = null
    open var image_url: String? = null
    open var source_id: String? = null
    open var source_name: String? = null
    open var source_url: String? = null
    open var language: String? = null
    open var country: Array<String>? = null
    open var category: Array<String>? = null
}
