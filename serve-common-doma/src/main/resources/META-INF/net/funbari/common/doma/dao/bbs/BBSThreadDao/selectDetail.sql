select
	thread.thread_id,
	thread.request_kind,
	thread.post_user_id,
	thread.title,
	thread.text,
	thread.status,
	thread.create_time,
	thread.attach_file1,
	thread.attach_file2,
	thread.attach_file3,
	auth_user.user_name
from
	bbs_thread as thread

inner join auth_user
on
	auth_user.user_id = thread.post_user_id

where
	thread.thread_id = /* threadId */'29'
;