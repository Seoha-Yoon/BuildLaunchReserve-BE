CREATE TABLE IF NOT EXISTS member (
    member_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nickname VARCHAR(50),
    email VARCHAR(30),
    slack_user_id VARCHAR(20),
    profile_image_url VARCHAR(1000),
    team_id BIGINT,
    center_id BIGINT,
    status VARCHAR(20),
    created_at DATETIME,
    updated_at DATETIME
) ENGINE = InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;