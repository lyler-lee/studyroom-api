-- ① postgres(관리자) 계정으로 접속해서 실행합니다. (DBeaver: localhost · 5432 · postgres)
--    수업용 DB와 계정을 만듭니다. 이미 있으면 "already exists" 오류가 나는데 무시해도 됩니다.
CREATE ROLE studyroom_app LOGIN PASSWORD 'studyroom1234';
CREATE DATABASE studyroom OWNER studyroom_app ENCODING 'UTF8';
