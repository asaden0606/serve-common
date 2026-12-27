package net.funbari.common.news.model

import net.funbari.common.doma.entity.news.NewsArticleEntity
import net.funbari.common.doma.spec.news.NewsCronSpec

open class NewsTopResponse_Category : NewsCronSpec() {
    open var articles: MutableList<NewsArticleEntity> = ArrayList()
}
