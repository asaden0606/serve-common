with group_max as(
	select
		news_cron_id,
		count(*) as max
	from
		news_article
	group by
		news_cron_id
)

select
	news_cron.news_cron_id,
	news_cron.user_id,
	news_cron.cron_type,
	news_cron.cron_val,
	news_cron.cron_name,
	coalesce(group_max.max, 0) as max
from
	news_cron

left outer join group_max
	on group_max.news_cron_id = news_cron.news_cron_id
;