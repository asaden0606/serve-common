package net.funbari.common.news.model

import net.funbari.common.doma.entity.news.NewsArticleEntity

open class NewsArticleResponse {
    open var articles: MutableList<NewsArticleEntity> = ArrayList()
}
