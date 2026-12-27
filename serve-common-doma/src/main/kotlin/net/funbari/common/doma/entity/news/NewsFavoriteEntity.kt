package net.funbari.common.doma.entity.news

import org.seasar.doma.Column
import org.seasar.doma.Entity
import org.seasar.doma.Id
import org.seasar.doma.Table

@Entity
@Table(name = "news_favorite")
class NewsFavoriteEntity {
    @Id
    @Column(name = "user_id")
    var userId: Int = 0

    @Id
    @Column(name = "source")
    var source: String = ""
}
