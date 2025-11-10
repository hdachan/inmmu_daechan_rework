-- -- 지점 데이터 삽입
-- INSERT INTO branch (branch_name, is_active) VALUES
-- ('본사팀', TRUE),
-- ('동탄', TRUE),
-- ('천안', TRUE),
-- ('인천', TRUE),
-- ('청주', TRUE),
-- ('수원', TRUE),
-- ('안양', TRUE),
-- ('대전', TRUE),
-- ('원주', TRUE),
-- ('김포', TRUE),
-- ('대학로', TRUE),
-- ('기흥', TRUE),
-- ('신촌', TRUE),
-- ('동성로', TRUE),
-- ('양정', TRUE);
--
-- 운영자 (로그인 ID: admin, 비밀번호: admin)
INSERT INTO staff (branch_id, staff_name, login_id, password_hash, role, staff_status, join_at)
VALUES ((SELECT branch_id FROM branch WHERE branch_name = '본사팀'), '관리자', 'admin',
        '$2a$10$DnTQiC3cQZ4Rm/6lfakfNOxwVgRy9rO/nD8YSEIFlYhQUgxScGGHe', 'HEADOFFICE', 'ACTIVE', NOW());

-- 강사 (로그인 ID: instructor1, 비밀번호: admin)
INSERT INTO staff (branch_id, staff_name, login_id, password_hash, role, staff_status, join_at)
VALUES ((SELECT branch_id FROM branch WHERE branch_name = '동탄'), '강사', 'instructor2',
        '1234', 'INSTRUCTOR', 'ACTIVE', NOW());

-- -- 과목
INSERT INTO course (course_name) VALUES ('VOCAL');
INSERT INTO course (course_name) VALUES ('PIANO');
INSERT INTO course (course_name) VALUES ('GUITAR');
INSERT INTO course (course_name) VALUES ('DRUM');
INSERT INTO course (course_name) VALUES ('BASS');
INSERT INTO course (course_name) VALUES ('DRUM');
INSERT INTO course (course_name) VALUES ('MIDI');
INSERT INTO course (course_name) VALUES ('COMPOSITION');
INSERT INTO course (course_name) VALUES ('RECORDING');
INSERT INTO course (course_name) VALUES ('UKULELE');
INSERT INTO course (course_name) VALUES ('RAP');
INSERT INTO course (course_name) VALUES ('ONEDAYCLASS');
INSERT INTO course (course_name) VALUES ('ADMIN');


--
-- -- 회원
-- INSERT INTO users (branch_id, reg_status, username, phone, secondPhone, location, location_detail, join_at, aligo, isTexted, trial_staff_id, trial_course_id, trial_memo)
-- VALUES ((SELECT branch_id FROM branch WHERE branch_name = '동탄'), 'REG', '김민지', '01012345678', '01087654321', '화성시', '산척동', NOW(), false, false,
--         (SELECT staff_id FROM staff WHERE login_id = 'instructor1'),
--         (SELECT course_id FROM course WHERE course_name = 'PIANO'), '피아노 레슨 관심 있음');
--
-- INSERT INTO users (branch_id, reg_status, username, phone, secondPhone, location, location_detail, join_at, aligo, isTexted, trial_staff_id, trial_course_id, trial_memo)
-- VALUES ((SELECT branch_id FROM branch WHERE branch_name = '동탄'), 'REG', '강해린', '01098765432', '01056781234', '화성시', '능동', NOW(), false, false,
--         (SELECT staff_id FROM staff WHERE login_id = 'instructor1'),
--         (SELECT course_id FROM course WHERE course_name = 'VOCAL'), '보컬 수업 문의함');
--
--
-- -- 수강 데이터 삽입
-- INSERT INTO class (user_id, course_id, staff_id, branch_id, start_at, drop_at, class_status)
-- VALUES (
--     (SELECT user_id FROM users WHERE username = '김민지'),
--     (SELECT course_id FROM course WHERE course_name = 'PIANO'),
--     (SELECT staff_id FROM staff WHERE login_id = 'instructor1'),
--     (SELECT branch_id FROM branch WHERE branch_name = '동탄'),
--     NOW(), NULL, 'PAID'
-- );
--
-- INSERT INTO class (user_id, course_id, staff_id, branch_id, start_at, drop_at, class_status)
-- VALUES (
--     (SELECT user_id FROM users WHERE username = '강해린'),
--     (SELECT course_id FROM course WHERE course_name = 'VOCAL'),
--     (SELECT staff_id FROM staff WHERE login_id = 'instructor1'),
--     (SELECT branch_id FROM branch WHERE branch_name = '동탄'),
--     NOW(), NULL, 'PAID'
-- );
--
-- --수강권 데이터 삽입
-- INSERT INTO session (class_id, balance)
-- VALUES ((SELECT class_id FROM class WHERE user_id = (SELECT user_id FROM users WHERE username = '김민지')), 4);
--
-- INSERT INTO session (class_id, balance)
-- VALUES ((SELECT class_id FROM class WHERE user_id = (SELECT user_id FROM users WHERE username = '강해린')), 8);
--
--
-- -- 결제 상태 정의
-- INSERT INTO pay_status (pay_status_name, pay_status_detail) VALUES ('PAYMENT', NULL);
-- INSERT INTO pay_status (pay_status_name, pay_status_detail) VALUES ('REFUND', '개인사정');
--
-- -- 결제 방법 정의
-- INSERT INTO pay_method (pay_method_name) VALUES ('CARD');
-- INSERT INTO pay_method (pay_method_name) VALUES ('BANK');
--
-- -- 결제 이력 (김민지: 4회 결제, 카드 결제)
-- INSERT INTO pay_history (session_id, class_id, count, pay_date, payStatus_id, payMethod_id)
-- VALUES (
--     (SELECT session_id FROM session WHERE class_id = (SELECT class_id FROM class WHERE user_id = (SELECT user_id FROM users WHERE username = '김민지'))),
--     (SELECT class_id FROM class WHERE user_id = (SELECT user_id FROM users WHERE username = '김민지')),
--     4, NOW(),
--     (SELECT pay_status_id FROM pay_status WHERE pay_status_name = 'PAYMENT'),
--     (SELECT pay_method_id FROM pay_method WHERE pay_method_name = 'CARD')
-- );
--
-- -- 결제 이력 (강해린: 8회 결제, 은행 계좌 결제)
-- INSERT INTO pay_history (session_id, class_id, count, pay_date, payStatus_id, payMethod_id)
-- VALUES (
--     (SELECT session_id FROM session WHERE class_id = (SELECT class_id FROM class WHERE user_id = (SELECT user_id FROM users WHERE username = '강해린'))),
--     (SELECT class_id FROM class WHERE user_id = (SELECT user_id FROM users WHERE username = '강해린')),
--     8, NOW(),
--     (SELECT pay_status_id FROM pay_status WHERE pay_status_name = 'PAYMENT'),
--     (SELECT pay_method_id FROM pay_method WHERE pay_method_name = 'BANK')
-- );
