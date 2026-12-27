package net.funbari.common.doma.entity.news

import org.seasar.doma.Column
import org.seasar.doma.Entity
import org.seasar.doma.Id
import org.seasar.doma.Table
import java.time.LocalDateTime

@Entity
@Table(name = "news_article")
class NewsArticleEntity {
    @Id
    @Column(name = "news_cron_id")
    var newsCronId: Int = 0

    @Id
    @Column(name = "url")
    var url: String = ""

    @Column(name = "urltoimage")
    var urlToImage: String? = null

    @Column(name = "description")
    var description: String? = null

    @Column(name = "title")
    var title: String? = null

    @Column(name = "publishedat")
    var publishedAt: LocalDateTime? = null

    @Column(name = "source")
    var source: String? = null
}
