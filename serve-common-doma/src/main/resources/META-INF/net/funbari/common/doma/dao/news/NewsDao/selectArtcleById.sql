select
	/*%expand */*
from
	news_article
where
	news_cron_id = /* newsCronId */'9'
	and url = /* url */'https://news.yahoo.co.jp/pickup/6512378'
;