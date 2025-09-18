CREATE TABLE IF NOT EXISTS policy (
    policy_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    avail_start_time TIME,
    avail_end_time TIME,
    avail_day_code VARCHAR(10),
    avail_reserve_day_before INT,
    interval_min INT,
    avail_count_per_day INT,
    status VARCHAR(20),
    created_at DATETIME,
    updated_at DATETIME
) ENGINE = InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;