# PostgreSQL 16 이미지에 SQL 파일 두 개를 추가한 DB 이미지입니다.
FROM postgres:16

# 이 폴더에 복사한 SQL 은 DB 를 처음 만들 때 한 번, 파일 이름 순서대로(01 → 02) 자동 실행된다
COPY --chmod=644 01_schema.sql 02_seed.sql /docker-entrypoint-initdb.d/
