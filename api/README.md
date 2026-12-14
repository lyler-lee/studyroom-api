# 스터디룸 예약 API

Spring Boot 3.5 · Java 21 · JPA · JWT · WebSocket. 완성된 프로젝트입니다.

## 내 PC 에서 실행하기

1. DB: `database` 폴더의 `00_create_db.sql`(관리자 연결) → `01_schema.sql` → `02_seed.sql`(studyroom_app / studyroom1234)
2. IntelliJ 로 이 `api` 폴더를 열고 `StudyroomApiApplication` ▶ → http://localhost:8080/swagger-ui.html

## 서버에 배포하기

`..\deploy` 폴더와 배포 자료의 `따라하기_배포.md` 를 참고합니다. 서버에서는 DB 를 따로 준비하지 않습니다. `deploy` 의 compose 가 DB 컨테이너를 함께 실행하고 `01` · `02` SQL 을 자동으로 실행합니다.

```powershell
.\gradlew bootJar
copy build\libs\studyroom-api-0.0.1-SNAPSHOT.jar ..\deploy\app.jar
```

## 설정값 (환경 변수)

| 이름 | 기본값 (내 PC) | 서버에서 |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/studyroom` | `jdbc:postgresql://db:5432/studyroom` |
| `DB_USERNAME` · `DB_PASSWORD` | `studyroom_app` · `studyroom1234` | `deploy/.env` 의 값 |
| `JWT_SECRET` | 수업용 값 | `deploy/.env` 의 값 |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:[*]` | 화면을 켠 주소 |
| `SENSOR_KEY` | `studyroom-sensor-2026` | `deploy/.env` 의 값 |

## 기본 계정

`kim@studyroom.kr` · `lee@studyroom.kr` · `park@studyroom.kr` / `user1234`, `admin@studyroom.kr` / `admin1234`

## 점검 프로그램

```powershell
java checker\ApiCheck.java                                    # 내 PC 의 api
$env:API_BASE = "http://100.95.33.60:8N02"; java checker\ApiCheck.java   # 서버에 올린 api
```

`결과: 통과 74 · 실패 0` 이면 정상입니다. 점검 프로그램이 방과 예약을 만들어 두므로, 점검한 뒤 처음 상태로 돌리려면 서버에서 `docker compose down -v` 후 다시 `up` 합니다.
