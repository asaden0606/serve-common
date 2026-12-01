select
	bbs_thread.thread_id,
	bbs_thread.request_kind,
	bbs_thread.title,
	bbs_thread.status,
	bbs_thread.res_num,
	auth_user.user_name,
	bbs_thread.update_time
from
	bbs_thread
	left outer join auth_user
		on auth_user.user_id = bbs_thread.last_user_id
where
	1 = 1
	/*%if kind != null && kind != "all" */
	and bbs_thread.request_kind = /* kind */'bug'
	/*%end */
	/*%if status != null && status != "all" */
	and bbs_thread.status = /* status */'active'
	/*%end */
order by
	bbs_thread.update_time desc
;
