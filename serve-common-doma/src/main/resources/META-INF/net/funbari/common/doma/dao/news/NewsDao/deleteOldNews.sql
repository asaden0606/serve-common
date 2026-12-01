delete
from
	news_article
where
	publishedat < current_date - 30
;