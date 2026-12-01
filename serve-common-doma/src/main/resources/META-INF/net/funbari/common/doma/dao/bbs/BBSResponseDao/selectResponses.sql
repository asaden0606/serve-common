select
	response.response_no,
	response.text,
	response.create_time,
	response.post_user_id,
	response.attach_file1,
	response.attach_file2,
	response.attach_file3,
	auth_user.user_name
from
	bbs_response as response

inner join auth_user
on auth_user.user_id = response.post_user_id

where
	response.thread_id = /* threadId */'6'

order by
	response.response_no
;