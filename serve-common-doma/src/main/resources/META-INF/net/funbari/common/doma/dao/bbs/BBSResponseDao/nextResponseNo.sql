select
	coalesce(max(response_no), 0) + 1
from
	bbs_response
where
	thread_id = /* threadId */6
;


