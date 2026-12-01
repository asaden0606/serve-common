select
	/*%expand */*
from
	auth_user
where
	user_id = /* userId */'2'
;