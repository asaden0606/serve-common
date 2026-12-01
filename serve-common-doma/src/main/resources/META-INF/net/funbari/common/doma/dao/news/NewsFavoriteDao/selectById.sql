select
	/*%expand */*
from
	news_favorite
where
	user_id = /* userId */'2'
	and  source = /* source */'Famitsu.com'
;