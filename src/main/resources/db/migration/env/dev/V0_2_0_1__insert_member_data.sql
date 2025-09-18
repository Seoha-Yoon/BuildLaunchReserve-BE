INSERT INTO member(nickname, email, slack_user_id, profile_image_url, team_id, center_id, status, created_at, updated_at)
VALUES ('Ray(김기윤)', 'kiyoon123@lgcns.com', 'MOCKUSERID07', 'https://slack.profile.img',
        (SELECT team_id FROM team WHERE name='데브옵스자동화팀'),
        (SELECT center_id FROM center WHERE name='LAUNCH'),
        'ACTIVE',now(), now());