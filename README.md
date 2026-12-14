# studyroom — 스터디룸 예약 (api · web · 서버 배포용 파일)

| 폴더 | 내용 | 사용하는 곳 |
|---|---|---|
| `api/` | Spring Boot API 서버 (완성본). 여기에서 jar 를 빌드합니다 | 내 PC 에서 빌드 → 서버에서 실행 |
| `deploy/` | 서버에 올릴 폴더. 도커 파일과 설정이 들어 있습니다 | scp 로 서버에 복사 |
| `web/` | 웹 화면 (완성본). 서버에 올리지 않습니다 | 내 PC 에서 실행 |

## 순서

`따라하기_배포.md` 의 ① ~ ⑨ 를 따라 합니다. `NN` 은 내 번호(두 자리)입니다. 요약하면 다음과 같습니다.

```powershell
PS> ssh team7@100.95.33.60          # 접속한 뒤:  mkdir sNN
PS> cd C:\java-class\studyroom\api
PS> .\gradlew bootJar
PS> copy build\libs\studyroom-api-0.0.1-SNAPSHOT.jar ..\deploy\app.jar
PS> notepad ..\deploy\.env          # sNN · 87NN 두 줄 수정
PS> cd C:\java-class\studyroom
PS> scp -r deploy team7@100.95.33.60:~/sNN/
```

```bash
$ cd sNN/deploy
$ docker compose up -d --build
```

```powershell
PS> cd C:\java-class\studyroom\web
PS> copy .env.example .env
PS> notepad .env                    # VITE_API_BASE_URL=http://100.95.33.60:87NN
PS> npm ci
PS> npm run start
```

## 확인

- Swagger: `http://100.95.33.60:87NN/swagger-ui.html`
- 웹 화면: `http://localhost:5173` → 김민지 버튼 → 로그인. 계정: `kim@studyroom.kr` / `user1234`

## deploy 폴더

| 파일 | 역할 |
|---|---|
| `Dockerfile` | api 이미지를 만든다 (자바 21 + `app.jar`) |
| `database/Dockerfile` · `01_schema.sql` · `02_seed.sql` | DB 이미지를 만든다 (PostgreSQL 16 + SQL 파일 두 개) |
| `compose.yaml` | DB 를 먼저 실행하고, 준비되면 api 를 실행한다 |
| `.env` | 내 번호가 들어가는 두 줄과 비밀번호. **NN 을 내 번호로 바꿉니다** |
| `app.jar` | 들어 있지 않습니다. 내 PC 에서 빌드해서 넣습니다 |
