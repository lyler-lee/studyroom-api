-- ③ 기본 데이터. 01_schema.sql 다음에 실행합니다.
-- 비밀번호: admin@studyroom.kr / admin1234,  kim·lee·park@studyroom.kr / user1234 (BCrypt 로 암호화해 둔 값)
INSERT INTO users (email, password, name, role, created_at, updated_at) VALUES
  ('admin@studyroom.kr', '$2a$10$pBWXC2bup1LB8lQ64WL1Q.j2yIYFipqTmZ/Ua6VDhwx4BW9C6p6yK', '관리자', 'ADMIN', NOW(), NOW()),
  ('kim@studyroom.kr',   '$2a$10$tQp.luba82a.6N0qZNNTv.eiG8cZz84jUk08a9plx3E3FG/OcswCS', '김민지', 'USER',  NOW(), NOW()),
  ('lee@studyroom.kr',   '$2a$10$tQp.luba82a.6N0qZNNTv.eiG8cZz84jUk08a9plx3E3FG/OcswCS', '이서준', 'USER',  NOW(), NOW()),
  ('park@studyroom.kr',  '$2a$10$tQp.luba82a.6N0qZNNTv.eiG8cZz84jUk08a9plx3E3FG/OcswCS', '박하윤', 'USER',  NOW(), NOW());

INSERT INTO rooms (name, capacity, location, description, open_time, close_time, created_by, created_at, updated_by, updated_at) VALUES
  ('스터디룸 A',  4, '본관 3층',   '창가 쪽 4인실',              '09:00', '21:00', 'admin@studyroom.kr', NOW(), 'admin@studyroom.kr', NOW()),
  ('스터디룸 B',  6, '본관 3층',   '조별 과제용 6인실',          '09:00', '21:00', 'admin@studyroom.kr', NOW(), 'admin@studyroom.kr', NOW()),
  ('스터디룸 C',  8, '본관 4층',   '큰 화이트보드가 있는 8인실', '09:00', '21:00', 'admin@studyroom.kr', NOW(), 'admin@studyroom.kr', NOW()),
  ('세미나실',   12, '별관 1층',   '발표 연습용 12인실',         '09:00', '18:00', 'admin@studyroom.kr', NOW(), 'admin@studyroom.kr', NOW()),
  ('미디어실',    6, '별관 2층',   '화상회의·녹화용',            '10:00', '20:00', 'admin@studyroom.kr', NOW(), 'admin@studyroom.kr', NOW()),
  ('1인 집중실',  1, '도서관 2층', '혼자 쓰는 방',               '08:00', '22:00', 'admin@studyroom.kr', NOW(), 'admin@studyroom.kr', NOW());

INSERT INTO facilities (name) VALUES
  ('화이트보드'), ('모니터'), ('빔프로젝터'), ('화상회의 카메라'), ('멀티탭');

-- 방마다 있는 시설 (방 번호, 시설 번호)
INSERT INTO room_facilities (room_id, facility_id) VALUES
  (1, 1), (1, 5),
  (2, 1), (2, 2), (2, 5),
  (3, 1), (3, 2), (3, 5),
  (4, 1), (4, 3), (4, 5),
  (5, 2), (5, 4), (5, 5),
  (6, 5);

INSERT INTO reservations (room_id, user_id, head_count, purpose, start_at, end_at, status, canceled_at, created_by, created_at, updated_by, updated_at) VALUES
  (1, 2, 3, '자바 스터디',       '2026-12-01 10:00', '2026-12-01 12:00', 'RESERVED', NULL, 'kim@studyroom.kr',  NOW(), 'kim@studyroom.kr',  NOW()),
  (1, 3, 2, '면접 준비',         '2026-12-01 14:00', '2026-12-01 15:00', 'RESERVED', NULL, 'lee@studyroom.kr',  NOW(), 'lee@studyroom.kr',  NOW()),
  (2, 4, 5, '캡스톤 회의',       '2026-12-01 10:00', '2026-12-01 13:00', 'RESERVED', NULL, 'park@studyroom.kr', NOW(), 'park@studyroom.kr', NOW()),
  (4, 3, 9, '기말 발표 연습',    '2026-12-01 14:00', '2026-12-01 16:00', 'RESERVED', NULL, 'lee@studyroom.kr',  NOW(), 'lee@studyroom.kr',  NOW()),
  (5, 2, 4, '팀 화상회의',       '2026-12-01 10:00', '2026-12-01 11:00', 'RESERVED', NULL, 'kim@studyroom.kr',  NOW(), 'kim@studyroom.kr',  NOW()),
  (3, 4, 6, '알고리즘 스터디',   '2026-12-01 16:00', '2026-12-01 18:00', 'CANCELED', '2026-11-28 09:30', 'park@studyroom.kr', NOW(), 'park@studyroom.kr', NOW()),
  (1, 2, 4, '자바 스터디',       '2026-12-02 10:00', '2026-12-02 12:00', 'RESERVED', NULL, 'kim@studyroom.kr',  NOW(), 'kim@studyroom.kr',  NOW()),
  (2, 3, 4, 'SQL 복습',          '2026-12-02 13:00', '2026-12-02 15:00', 'RESERVED', NULL, 'lee@studyroom.kr',  NOW(), 'lee@studyroom.kr',  NOW()),
  (3, 4, 7, '캡스톤 회의',       '2026-12-02 10:00', '2026-12-02 12:00', 'RESERVED', NULL, 'park@studyroom.kr', NOW(), 'park@studyroom.kr', NOW()),
  (6, 2, 1, '자격증 공부',       '2026-12-02 18:00', '2026-12-02 21:00', 'RESERVED', NULL, 'kim@studyroom.kr',  NOW(), 'kim@studyroom.kr',  NOW()),
  (1, 4, 2, '포트폴리오 정리',   '2026-12-03 10:00', '2026-12-03 11:00', 'RESERVED', NULL, 'park@studyroom.kr', NOW(), 'park@studyroom.kr', NOW()),
  (4, 3, 10, '졸업 작품 발표',   '2026-12-03 13:00', '2026-12-03 16:00', 'RESERVED', NULL, 'lee@studyroom.kr',  NOW(), 'lee@studyroom.kr',  NOW());

INSERT INTO notices (title, content, pinned, view_count, writer_id, created_by, created_at, updated_by, updated_at) VALUES
  ('스터디룸 이용 안내', '예약 시간 10분 전부터 입실할 수 있습니다. 예약은 정시 단위로 받습니다.', TRUE, 0, 1, 'admin@studyroom.kr', '2026-11-23 09:00', 'admin@studyroom.kr', '2026-11-23 09:00'),
  ('12월 휴관일 안내', '12월 25일은 휴관합니다.', FALSE, 0, 1, 'admin@studyroom.kr', '2026-11-25 09:00', 'admin@studyroom.kr', '2026-11-25 09:00');
