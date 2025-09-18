CREATE TABLE IF NOT EXISTS team (
    team_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30),
    status VARCHAR(20),
    center_id BIGINT,
    created_at DATETIME,
    updated_at DATETIME
    ) ENGINE = InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;