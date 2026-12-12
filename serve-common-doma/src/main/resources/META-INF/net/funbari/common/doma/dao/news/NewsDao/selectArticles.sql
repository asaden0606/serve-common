select
	news_cron_id,
	url,
	urltoimage,
	title,
	source,
	publishedat
from news_article

where
	1 = 1
	/*%if newsCronId != -2 && newsCronId != -1 */
	and news_cron_id = /* newsCronId*/9
	/*%end */


order by
	publishedat desc
;

