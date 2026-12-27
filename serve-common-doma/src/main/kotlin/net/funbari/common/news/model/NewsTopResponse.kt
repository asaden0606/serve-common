package net.funbari.common.news.model

open class NewsTopResponse {
    open var crons: MutableList<NewsTopResponse_Category> = ArrayList()
    open var favorites: MutableList<String> = ArrayList()

    open fun add(item: NewsTopResponse_Category) {
        this.crons.add(item)
    }

    open fun addCategory(item: NewsTopResponse_Category) {
        this.crons.add(item)
    }
}
