--지점, 이름, 핸드폰번호,세컨폰, 등록여부, 생년월일, 등록레퍼, 등록레퍼디테일, 거주(시), 거주 동, 가입일, 알리고, 텍스트, 체험강사id, 체험과목id,메모

INSERT INTO users (
    branch_id, username, phone,second_phone, reg_status, birth, user_refer, location, location_detail, join_at,
    aligo, is_texted, trial_staff_id, trial_course_id, user_refer_detail,trial_memo
) VALUES

    (2, '이대희', '01087892684', NULL, 'REG', '2000-01-01', 'BLOG', NULL, '화성시', '동탄', CURDATE(), TRUE, TRUE, 12, 1, NULL),

    (2, '윤주영', '01059409883', 'REG', '2000-01-01', 'BLOG', '화성시', '동탄', CURDATE(), TRUE, TRUE, 12, 1, NULL, NULL, NULL),
    (2, '김현기', '01024647926', 'REG', '2000-01-01', 'BLOG', '화성시', '동탄', CURDATE(), TRUE, TRUE, 12, 1, NULL, NULL, NULL),
    (2, '유여진', '01034851885', 'REG', '2000-01-01', 'BLOG', '화성시', '동탄', CURDATE(), TRUE, TRUE, 12, 1, NULL, NULL, NULL),
    (2, '서동호', '01023304660', 'REG', '2000-01-01', 'BLOG', '화성시', '동탄', CURDATE(), TRUE, TRUE, 12, 1, NULL, NULL, NULL),
    (2, '박하연', '01064238915', 'REG', '2000-01-01', 'BLOG', '화성시', '동탄', CURDATE(), TRUE, TRUE, 12, 1, NULL, NULL, NULL),
    (2, '조은채', '010-4402-8004', 'REG', '2000-01-01', 'BLOG', '화성시', '동탄', CURDATE(), TRUE, TRUE, 12, 1, NULL, NULL, NULL),
    (2, '박수빈', '01057393759', 'REG', '2000-01-01', 'BLOG', '화성시', '동탄', CURDATE(), TRUE, TRUE, 12, 1, NULL, NULL, NULL),
    (2, '채단비', '01072705050', 'REG', '2000-01-01', 'BLOG', '화성시', '동탄', CURDATE(), TRUE, TRUE, 12, 1, NULL, NULL, NULL),
    (2, '정다예', '01083852023', 'REG', '2000-01-01', 'BLOG', '화성시', '동탄', CURDATE(), TRUE, TRUE, 12, 1, NULL, NULL, NULL),
    (2, '김상연', '01085393342', 'REG', '2000-01-01', 'BLOG', '화성시', '동탄', CURDATE(), TRUE, TRUE, 12, 1, NULL, NULL, NULL);


--class insert
INSERT INTO class (user_id, course_id, staff_id, branch_id, start_at, drop_at, class_status, class_duration, class_memo)
VALUES

    (210, 1, 12, 2, '2025-02-01', '2025-03-01', 'DROP', 'ONE_HOUR', NULL),
    (211, 1, 12, 2, '2025-02-01', '2025-03-01', 'DROP', 'ONE_HOUR', NULL),
    (212, 1, 12, 2, '2025-02-01', '2025-03-01', 'DROP', 'ONE_HOUR', NULL);


    (201, 1, 12, 2, NOW(), NULL, 'PAID', 'ONE_HOUR', NULL),
    (202, 1, 12, 2, NOW(), NULL, 'PAID', 'ONE_HOUR', NULL),
    (203, 1, 12, 2, NOW(), NULL, 'NEED_PAY', 'ONE_HOUR', NULL),
    (204, 1, 12, 2, NOW(), NULL, 'PAID', 'ONE_HOUR', NULL),
    (205, 1, 12, 2, NOW(), NULL, 'PAID', 'ONE_HOUR', NULL),
    (206, 1, 12, 2, NOW(), NULL, 'NEED_PAY', 'ONE_HOUR', NULL),
    (207, 1, 12, 2, NOW(), NULL, 'HOLDING', 'ONE_HOUR', NULL),
    (208, 1, 12, 2, NOW(), NULL, 'HOLDING', 'ONE_HOUR', NULL),
    (209, 1, 12, 2, NOW(), NULL, 'HOLDING', 'ONE_HOUR', NULL),

    INSERT INTO session ()
    VALUES
    ()