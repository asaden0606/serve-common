package net.funbari.common.doma.entity.news

import org.seasar.doma.Column
import org.seasar.doma.Entity
import org.seasar.doma.Id
import org.seasar.doma.Table

@Entity
@Table(name = "news_cron")
class NewsCronEntity {
    @Id
    @Column(name = "news_cron_id")
    var newsCronId: Int? = null

    @Column(name = "cron_name")
    var cronName: String = ""

    @Column(name = "cron_type")
    var cronType: String = ""

    @Column(name = "cron_val")
    var cronVal: String = ""

    @Column(name = "user_id")
    var userId: Int = 0
}
