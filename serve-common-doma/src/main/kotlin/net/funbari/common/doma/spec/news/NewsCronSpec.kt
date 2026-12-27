package net.funbari.common.doma.spec.news

import org.seasar.doma.Column
import org.seasar.doma.Entity
import org.seasar.doma.Id

@Entity
open class NewsCronSpec {
    @Id
    @Column(name = "news_cron_id")
    var newsCronId: Int? = null

    @Column(name = "cron_name")
    var cronName: String? = null

    @Column(name = "cron_type")
    var cronType: String? = null

    @Column(name = "cron_val")
    var cronVal: String? = null

    @Column(name = "user_id")
    var userId: Int? = null

    @Column(name = "max")
    var max: Int? = null
}
