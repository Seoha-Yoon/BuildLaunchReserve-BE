INSERT INTO policy(avail_start_time,
                   avail_end_time,
                   avail_day_code,
                   interval_min,
                   avail_reserve_day_before,
                   avail_count_per_day,
                   status, created_at, updated_at)
VALUES('06:00:00', '19:00:00', 'ALL', 30, 7, 1, 'ACTIVE', now(), now());

