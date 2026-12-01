select
	user_id,
	user_name,
	email,
	is_admin
from
	auth_user
order by
	user_id asc
;
