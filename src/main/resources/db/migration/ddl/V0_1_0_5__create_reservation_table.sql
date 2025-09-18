CREATE TABLE IF NOT EXISTS reservation (
    reservation_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    thing_id BIGINT,
    member_id BIGINT,
    reservation_date DATE,
    reservation_start_time TIME,
    reservation_end_time TIME,
    status VARCHAR(20),
    noti_status VARCHAR(20),
    wait_priority INT,
    created_at DATETIME,
    updated_at DATETIME
    ) ENGINE = InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;