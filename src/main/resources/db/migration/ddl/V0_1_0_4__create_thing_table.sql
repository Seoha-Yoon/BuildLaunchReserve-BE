CREATE TABLE IF NOT EXISTS thing (
    thing_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    policy_id BIGINT,
    name VARCHAR(30),
    description VARCHAR(30),
    image_url TEXT,
    status VARCHAR(20),
    created_at DATETIME,
    updated_at DATETIME
) ENGINE = InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;