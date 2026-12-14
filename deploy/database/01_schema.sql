-- ② studyroom DB 에 studyroom_app 계정으로 접속해서 실행합니다.
--    (DBeaver: localhost · 5432 · Database=studyroom · studyroom_app / studyroom1234)
--    처음부터 다시 만들 때도 이 파일을 그대로 실행하면 됩니다 (DROP 후 CREATE).

DROP TABLE IF EXISTS notices;
DROP TABLE IF EXISTS reservations;
DROP TABLE IF EXISTS room_facilities;
DROP TABLE IF EXISTS facilities;
DROP TABLE IF EXISTS rooms;
DROP TABLE IF EXISTS users;

-- 회원
CREATE TABLE users (
    user_id     BIGSERIAL    PRIMARY KEY,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,              -- BCrypt 암호문 (60자)
    name        VARCHAR(30)  NOT NULL,
    role        VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'USER')),
    created_at  TIMESTAMP,
    updated_at  TIMESTAMP
);

-- 스터디룸 (운영 시간은 정시 단위: 09:00 ~ 21:00)
CREATE TABLE rooms (
    room_id     BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    capacity    INTEGER      NOT NULL CHECK (capacity >= 1),
    location    VARCHAR(100) NOT NULL,
    description VARCHAR(200),
    open_time   TIME         NOT NULL,
    close_time  TIME         NOT NULL,
    created_by  VARCHAR(100),
    created_at  TIMESTAMP,
    updated_by  VARCHAR(100),
    updated_at  TIMESTAMP,
    CHECK (close_time > open_time)
);

-- 시설 (화이트보드, 모니터 같은 "종류" 목록)
CREATE TABLE facilities (
    facility_id BIGSERIAL   PRIMARY KEY,
    name        VARCHAR(30) NOT NULL UNIQUE
);

-- 어느 방에 어느 시설이 있나 (방 하나에 시설 여러 개, 시설 하나가 여러 방에 → 가운데 표가 필요)
CREATE TABLE room_facilities (
    room_id     BIGINT NOT NULL REFERENCES rooms (room_id) ON DELETE CASCADE,
    facility_id BIGINT NOT NULL REFERENCES facilities (facility_id),
    PRIMARY KEY (room_id, facility_id)
);

-- 예약 (취소해도 행은 남기고 status 만 CANCELED)
CREATE TABLE reservations (
    reservation_id BIGSERIAL    PRIMARY KEY,
    room_id        BIGINT       NOT NULL REFERENCES rooms (room_id),
    user_id        BIGINT       NOT NULL REFERENCES users (user_id),
    head_count     INTEGER      NOT NULL CHECK (head_count >= 1),
    purpose        VARCHAR(100) NOT NULL,
    start_at       TIMESTAMP    NOT NULL,
    end_at         TIMESTAMP    NOT NULL,
    status         VARCHAR(20)  NOT NULL CHECK (status IN ('RESERVED', 'CANCELED')),
    canceled_at    TIMESTAMP,
    created_by     VARCHAR(100),
    created_at     TIMESTAMP,
    updated_by     VARCHAR(100),
    updated_at     TIMESTAMP,
    CHECK (end_at > start_at)
);
CREATE INDEX idx_reservations_room_time ON reservations (room_id, start_at, end_at);

-- 공지
CREATE TABLE notices (
    notice_id   BIGSERIAL    PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    content     TEXT         NOT NULL,
    pinned      BOOLEAN      NOT NULL DEFAULT FALSE,
    view_count  INTEGER      NOT NULL DEFAULT 0,
    writer_id   BIGINT       NOT NULL REFERENCES users (user_id),
    created_by  VARCHAR(100),
    created_at  TIMESTAMP,
    updated_by  VARCHAR(100),
    updated_at  TIMESTAMP
);
