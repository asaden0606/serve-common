select
	user_id,
	user_name,
	email,
	is_admin
from
	auth_user
where
	user_id = /* userId */'1'
;