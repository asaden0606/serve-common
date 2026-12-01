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
	news_cron.cron_type,
	news_cron.cron_val,
	news_cron.cron_name,
	group_max.max
from
	news_cron

inner join group_max
on group_max.news_cron_id = news_cron.news_cron_id
;