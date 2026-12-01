select
	news_cron_id,
	url,
	urltoimage,
	title,
	news_article.source,
	publishedat
from news_article


inner join news_favorite
on  news_favorite.source = news_article.source
	and news_favorite.user_id = /* userId */'2'


order by
	publishedat desc
;

