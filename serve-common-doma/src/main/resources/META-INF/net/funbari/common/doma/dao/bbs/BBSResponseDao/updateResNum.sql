with work_user as (
	select
		bbs_thread.post_user_id,
		response.post_user_id as max_res_user_id
	from
		bbs_thread


	left outer join bbs_response as response
	on response.thread_id = bbs_thread.thread_id
		and response.response_no = (
		select
				max(response_no)
		from
				bbs_response

		where
				thread_id = /* threadId */77
	)

	where
		bbs_thread.thread_id = /* threadId */77
)

update
	bbs_thread
set
	last_user_id = (
	select
		case
			WHEN max_res_user_id is NULL THEN
			post_user_id
			ELSE
			max_res_user_id
		END
	from
			work_user
),

	res_num = (
	select
			count(*)
	from
			bbs_response
	where
			thread_id = /* threadId */77
),

	update_time = now()

where
	thread_id = /* threadId */77
;
