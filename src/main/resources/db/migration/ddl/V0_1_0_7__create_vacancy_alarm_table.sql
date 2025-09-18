CREATE TABLE IF NOT EXISTS vacancy_alarm
(
    vacancy_alarm_id   bigint NOT NULL auto_increment primary key,
    vacancy_alarm_group_id bigint,
    day_of_week        int                                 not null,
    status             varchar(20)                         not null,
    vacancy_end_time   time                                null,
    vacancy_start_time time                                not null,
    member_id          bigint                              not null,
    thing_id           bigint                              not null,
    created_at         timestamp default CURRENT_TIMESTAMP null,
    updated_at         timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP
) ENGINE = InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

