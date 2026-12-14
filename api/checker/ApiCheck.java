import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 스터디룸 예약 API 점검 프로그램.
 * 서버(localhost:8080)를 켠 상태에서 api 폴더에서 실행합니다.
 *
 *   java checker\ApiCheck.java        → 1~8단계 전부
 *   java checker\ApiCheck.java 4      → 4단계(검색)만
 *
 *   1단계 인증 · 2단계 스터디룸 · 시설 · 공지 기본 · 3단계 예약 기본 · 실시간 연결
 *   4단계 스터디룸 검색 · 5단계 하루 시간표 · 6단계 예약 규칙 · 실시간 알림
 *   7단계 통계 · 8단계 예약 변경
 *
 * 서버에 올린 api 를 점검할 때는 환경변수 API_BASE 로 주소를 줍니다 (예: http://100.95.33.60:8702)
 */
public class ApiCheck {

    // 다른 주소의 서버를 점검하려면 환경변수 API_BASE 로 바꾼다 (예: http://localhost:8081)
    static final String BASE = System.getenv().getOrDefault("API_BASE", "http://localhost:8080");
    static final String WS = BASE.replaceFirst("^http", "ws");
    static final String SENSOR_KEY = "studyroom-sensor-2026";
    static final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    static final String TAG = String.valueOf(System.currentTimeMillis() % 100000);
    static final String DAY = "2027-03-10";
    static int ok = 0, fail = 0;
    static String hint = "";
    static String adminToken, kimToken, leeToken;

    public static void main(String[] args) throws Exception {
        int only = args.length > 0 ? Integer.parseInt(args[0]) : 0;
        if (!serverUp()) {
            System.out.println("[X] 서버에 연결할 수 없습니다: " + BASE);
            System.out.println("    → IntelliJ 에서 StudyroomApiApplication 을 실행했는지 확인하세요.");
            return;
        }
        stage1(only == 0 || only == 1);   // 토큰은 다른 단계에서도 쓰므로 항상 로그인은 한다
        if (adminToken == null || kimToken == null || leeToken == null) {
            System.out.println("\n로그인이 되지 않아 나머지 단계를 건너뜁니다. (DB 기본 데이터 02_seed.sql 을 넣었는지 확인)");
        } else {
            if (only == 0 || only == 2) stage2();
            if (only == 0 || only == 3) stage3();
            if (only == 0 || only == 4) stage4();
            if (only == 0 || only == 5) stage5();
            if (only == 0 || only == 6) stage6();
            if (only == 0 || only == 7) stage7();
            if (only == 0 || only == 8) stage8();
        }
        System.out.println();
        System.out.println("결과: 통과 " + ok + " · 실패 " + fail);
    }

    // ---------------- 1단계: 인증 ----------------
    static void stage1(boolean print) throws Exception {
        if (print) title(1, "인증  /auth (로그인 · JWT)", "AuthController · AuthService · jwt 패키지 · SecurityConfig");
        Res a = call("POST", "/auth/login", null, "{\"email\":\"admin@studyroom.kr\",\"password\":\"admin1234\"}");
        Res k = call("POST", "/auth/login", null, "{\"email\":\"kim@studyroom.kr\",\"password\":\"user1234\"}");
        Res l = call("POST", "/auth/login", null, "{\"email\":\"lee@studyroom.kr\",\"password\":\"user1234\"}");
        adminToken = text(a, "accessToken").orElse(null);
        kimToken = text(k, "accessToken").orElse(null);
        leeToken = text(l, "accessToken").orElse(null);
        if (!print) return;
        expect(a, 200, "accessToken", "관리자 로그인");
        expect(k, 200, "accessToken", "일반 사용자(kim) 로그인");
        expect(call("POST", "/auth/login", null, "{\"email\":\"kim@studyroom.kr\",\"password\":\"wrong\"}"), 400, "FAILURE_LOGIN", "틀린 비밀번호 → 400");
        expect(call("GET", "/auth/user-info", kimToken, null), 200, "\"role\":\"USER\"", "토큰으로 내 정보");
        expect(call("GET", "/auth/user-info", null, null), 401, "FAILURE_JWT_VERIFIED", "토큰 없이 → 401");
    }

    // ---------------- 2단계: 스터디룸 · 시설 · 공지 기본 ----------------
    static void stage2() throws Exception {
        title(2, "스터디룸 · 시설 · 공지 기본", "DB 기본 데이터(01 → 02) · RoomService · FacilityController · NoticeController");
        expect(call("GET", "/rooms/list", kimToken, null), 200, "\"roomId\":1", "방 목록");
        expect(call("GET", "/rooms/1", kimToken, null), 200, "\"facilities\":[\"화이트보드\",\"멀티탭\"]", "방 상세에 시설 이름 목록이 보임");
        expect(call("GET", "/facilities/list", kimToken, null), 200, "화상회의 카메라", "시설 목록");
        String body = room("점검방-" + TAG, 4, "09:00", "18:00", "[1,2]");
        expect(call("POST", "/rooms", kimToken, body), 403, "PERMISSION_DENIED", "USER 가 방 등록 → 403");
        Res created = call("POST", "/rooms", adminToken, body);
        expect(created, 200, "\"roomId\":", "ADMIN 이 시설 2개 있는 방 등록");
        expect(call("POST", "/rooms", adminToken, room("없는시설-" + TAG, 4, "09:00", "18:00", "[1,999]")), 404, "NOT_FOUND_FACILITY", "없는 시설 번호 → 404");
        expect(call("POST", "/rooms", adminToken, room("시간오류-" + TAG, 4, "18:00", "09:00", "[]")), 400, "INVALID_OPEN_HOURS", "닫는 시각이 더 이름 → 400");
        Optional<Long> id = number(created, "roomId");
        if (id.isEmpty()) { miss("등록이 안 되어 수정·삭제 점검을 건너뜁니다"); return; }
        expect(call("GET", "/rooms/" + id.get(), kimToken, null), 200, "\"facilities\":[\"화이트보드\",\"모니터\"]", "등록한 방의 시설 2개");
        expect(call("PUT", "/rooms/" + id.get(), adminToken, room("점검방-" + TAG, 6, "09:00", "20:00", "[5]")), 200, "SUCCESS", "방 수정 (시설을 멀티탭 하나로)");
        expect(call("GET", "/rooms/" + id.get(), kimToken, null), 200, "\"facilities\":[\"멀티탭\"]", "수정한 시설이 상세에 보임");
        expect(call("DELETE", "/rooms/" + id.get(), adminToken, null), 200, "SUCCESS", "예약 없는 방 삭제");
        expect(call("DELETE", "/rooms/1", adminToken, null), 409, "ROOM_IN_USE", "예약이 있는 1번 방 삭제 → 409");
        expect(call("POST", "/notices/list?page=0&limit=10", kimToken, "{}"), 200, "\"total\":", "공지 목록");
    }

    // ---------------- 3단계: 예약 기본 · 실시간 연결 ----------------
    static void stage3() throws Exception {
        title(3, "예약 기본 · 실시간 연결", "ReservationService · socket 패키지 · WebSocketConfig · SecurityPaths");
        Optional<Long> rid = number(call("POST", "/rooms", adminToken, room("예약점검-" + TAG, 4, "09:00", "18:00", "[1]")), "roomId");
        if (rid.isEmpty()) { miss("점검용 방을 만들지 못했습니다 (2단계부터 확인)"); return; }
        long roomId = rid.get();
        Res mine = call("POST", "/reservations", kimToken, rsv(roomId, 2, DAY + "T10:00:00", DAY + "T12:00:00"));
        expect(mine, 200, "\"reservationId\":", "kim 10~12시 예약");
        expect(call("POST", "/reservations", leeToken, rsv(roomId, 2, DAY + "T11:00:00", DAY + "T13:00:00")), 409, "RESERVATION_TIME_CONFLICT", "lee 11~13시 겹침 → 409");
        expect(call("POST", "/reservations", leeToken, rsv(roomId, 2, DAY + "T12:00:00", DAY + "T13:00:00")), 200, "\"reservationId\":", "lee 12~13시 (경계) → 200");
        expect(call("POST", "/reservations", kimToken, rsv(roomId, 9, DAY + "T15:00:00", DAY + "T16:00:00")), 400, "OVER_CAPACITY", "정원 4에 9명 → 400");
        String filter = "{\"searchTextData\":{\"roomId\":" + roomId + "}}";
        expect(call("POST", "/reservations/list?page=0&limit=10", kimToken, filter), 200, "\"total\":1", "kim 목록은 내 예약만 (total 1)");
        expect(call("POST", "/reservations/list?page=0&limit=10", adminToken, filter), 200, "\"purpose\":\"점검\"", "목록에 예약 목적이 보임");
        Optional<Long> kimId = number(mine, "reservationId");
        if (kimId.isPresent()) {
            expect(call("PUT", "/reservations/" + kimId.get() + "/cancel", leeToken, null), 403, "FORBIDDEN_ACCESS", "남의 예약 취소 → 403");
            expect(call("PUT", "/reservations/" + kimId.get() + "/cancel", kimToken, null), 200, "SUCCESS", "내 예약 취소");
        }

        check(connect("/ws/board?token=" + kimToken + "x") == null, "틀린 토큰으로 현황판 연결 → 거절");
        Board board = connect("/ws/board?token=" + kimToken);
        check(board != null, "토큰으로 현황판 연결 (/ws/board)");
        check(connect("/ws/sensor?key=wrong") == null, "틀린 열쇠로 센서 연결 → 거절");
        Board sensor = connect("/ws/sensor?key=" + SENSOR_KEY);
        check(sensor != null, "센서 열쇠로 센서 연결 (/ws/sensor)");
        if (board != null && sensor != null) {
            sensor.socket.sendText("{\"roomId\":" + roomId + ",\"count\":3}", true).join();
            String got = board.waitFor("OCCUPANCY", "\"roomId\":" + roomId);
            check(got != null && got.contains("\"count\":3"), "센서가 보낸 값이 현황판 화면으로 전달됨 (기기 → 서버 → 화면)");
        }
        close(board);
        close(sensor);
    }

    // ---------------- 4단계: 스터디룸 검색 ----------------
    static void stage4() throws Exception {
        title(4, "스터디룸 검색  POST /rooms/search", "RoomRepository.search(@Query) · RoomService.search · RoomController.searchRoom · SecurityConfig");
        String url = "/rooms/search?page=0&limit=10";
        Res all = call("POST", url, kimToken, "{}");
        expect(all, 200, "\"result\":[", "조건 없이 검색 (USER)");
        if (all.status() == 403) System.out.println("       → SecurityConfig: POST /rooms/search 를 /rooms/** ADMIN 규칙보다 위에 authenticated() 로");
        expect(call("POST", url, kimToken, cond("\"keyword\":\"도서관\"")), 200, "\"total\":1", "keyword 도서관 → 1개 (1인 집중실)");
        expect(call("POST", url, kimToken, cond("\"minCapacity\":8")), 200, "\"total\":2", "8명 이상 → 2개 (스터디룸 C, 세미나실)");
        expect(call("POST", url, kimToken, cond("\"facilityIds\":[2,4]")), 200, "\"total\":1", "모니터와 화상회의 카메라가 모두 있는 방 → 1개 (미디어실)");
        Res free = call("POST", url, kimToken, cond("\"keyword\":\"본관\",\"startAt\":\"2026-12-01T10:00:00\",\"endAt\":\"2026-12-01T12:00:00\""));
        expect(free, 200, "\"total\":1", "본관에서 12월 1일 10~12시에 빈 방 → 1개");
        check(free.body().contains("스터디룸 C") && !free.body().contains("스터디룸 A"), "예약이 있는 A·B 는 빠지고, 취소된 예약만 있던 C 가 나옴");
        Res late = call("POST", url, kimToken, cond("\"keyword\":\"별관\",\"startAt\":\"2026-12-01T19:00:00\",\"endAt\":\"2026-12-01T20:00:00\""));
        check(late.status() == 200 && late.body().contains("\"total\":1") && late.body().contains("미디어실"), "별관에서 19~20시에 운영 중인 빈 방 → 미디어실 1개 (18시에 닫는 세미나실은 빠짐)");
        Res sorted = call("POST", "/rooms/search?page=0&limit=1", kimToken, "{\"sortData\":{\"key\":\"capacity\",\"value\":\"desc\"},\"searchTextData\":{\"keyword\":\"본관\"}}");
        check(sorted.status() == 200 && sorted.body().contains("스터디룸 C") && !sorted.body().contains("스터디룸 A") && sorted.body().contains("\"total\":3"), "본관 · 정원 큰 순 · limit=1 → 스터디룸 C 한 줄, total 은 3");
        expect(call("POST", url, kimToken, cond("\"minCapacity\":4")), 200, "\"facilities\":[\"화이트보드\",\"멀티탭\"]", "결과마다 시설 이름 목록이 붙음");
        expect(call("POST", url, kimToken, cond("\"startAt\":\"2026-12-01T12:00:00\",\"endAt\":\"2026-12-01T10:00:00\"")), 400, "INVALID_RESERVATION_TIME", "끝이 시작보다 빠른 시간 조건 → 400");
    }

    // ---------------- 5단계: 하루 시간표 ----------------
    static void stage5() throws Exception {
        title(5, "하루 시간표  GET /rooms/{roomId}/timetable", "Reservation.overlaps · ReservationRepository.findDayReservations · RoomService.findTimetable · RoomController.findTimetable");
        Res t = call("GET", "/rooms/1/timetable?date=2026-12-01", kimToken, null);
        expect(t, 200, "\"slots\":[", "1번 방 12월 1일 시간표");
        check(count(t.body(), "\"startTime\":") == 12, "9시에 열고 21시에 닫는 방 → 12칸 · 실제 " + count(t.body(), "\"startTime\":") + "칸");
        check(count(t.body(), "\"reserved\":true") == 3, "예약된 칸 3개 (10시·11시·14시) · 실제 " + count(t.body(), "\"reserved\":true") + "개");
        check(t.body().contains("\"startTime\":\"10:00:00\",\"endTime\":\"11:00:00\",\"reserved\":true,\"reservationId\":1,\"reserverName\":\"김민지\",\"mine\":true"), "10시 칸: kim 이 보면 mine 이 true");
        Res lee = call("GET", "/rooms/1/timetable?date=2026-12-01", leeToken, null);
        check(lee.body().contains("\"reserverName\":\"김민지\",\"mine\":false"), "같은 칸을 lee 가 보면 mine 이 false");
        Res seminar = call("GET", "/rooms/4/timetable?date=2026-12-01", kimToken, null);
        check(count(seminar.body(), "\"startTime\":") == 9, "9시~18시 세미나실 → 9칸 · 실제 " + count(seminar.body(), "\"startTime\":") + "칸");
        Res empty = call("GET", "/rooms/3/timetable?date=2026-12-01", kimToken, null);
        check(empty.status() == 200 && count(empty.body(), "\"reserved\":true") == 0, "취소된 예약은 시간표에 나오지 않음 (3번 방)");
        expect(call("GET", "/rooms/999999/timetable?date=2026-12-01", kimToken, null), 404, "NOT_FOUND_ROOM", "없는 방 → 404");
        expect(call("GET", "/rooms/1/timetable", kimToken, null), 400, "INVALID_REQUEST", "date 없음 → 400");
    }

    // ---------------- 6단계: 예약 규칙 · 실시간 알림 ----------------
    static void stage6() throws Exception {
        title(6, "예약 규칙 · 실시간 알림", "ErrorCode · Room.isOpenDuring · ReservationService(checkTimeOrder · checkRoomRules · publishEvent)");
        Optional<Long> rid = number(call("POST", "/rooms", adminToken, room("규칙점검-" + TAG, 4, "09:00", "18:00", "[]")), "roomId");
        if (rid.isEmpty()) { miss("점검용 방을 만들지 못했습니다 (2단계부터 확인)"); return; }
        long roomId = rid.get();
        expect(call("POST", "/reservations", kimToken, rsv(roomId, 2, DAY + "T10:30:00", DAY + "T12:00:00")), 400, "INVALID_TIME_UNIT", "10시 30분 시작 → 400 (정시 단위)");
        expect(call("POST", "/reservations", kimToken, rsv(roomId, 2, DAY + "T17:00:00", DAY + "T19:00:00")), 400, "OUT_OF_OPEN_HOURS", "18시에 닫는 방을 19시까지 → 400");
        expect(call("POST", "/reservations", kimToken, rsv(roomId, 2, DAY + "T08:00:00", DAY + "T10:00:00")), 400, "OUT_OF_OPEN_HOURS", "9시에 여는 방을 8시부터 → 400");
        expect(call("POST", "/reservations", kimToken, rsv(roomId, 2, DAY + "T17:00:00", DAY + "T18:00:00")), 200, "\"reservationId\":", "17~18시 (닫는 시각까지) → 200");

        Board board = connect("/ws/board?token=" + leeToken);
        if (board == null) { miss("현황판에 연결하지 못했습니다 (3단계부터 확인)"); return; }
        Res made = call("POST", "/reservations", kimToken, rsv(roomId, 2, DAY + "T13:00:00", DAY + "T14:00:00"));
        String created = board.waitFor("RESERVATION_CREATED", "\"roomId\":" + roomId);
        check(made.status() == 200 && created != null, "kim 이 예약하면 lee 의 화면에 RESERVATION_CREATED 가 옴");
        check(created != null && created.contains("\"reserverName\":\"김민지\""), "알림에 예약자 이름·시간이 들어 있음");
        Optional<Long> id = number(made, "reservationId");
        if (id.isPresent()) {
            call("PUT", "/reservations/" + id.get() + "/cancel", kimToken, null);
            check(board.waitFor("RESERVATION_CANCELED", "\"reservationId\":" + id.get()) != null, "취소하면 RESERVATION_CANCELED 가 옴");
        }
        call("POST", "/reservations", kimToken, rsv(roomId, 2, DAY + "T17:00:00", DAY + "T18:00:00"));
        check(board.waitFor("RESERVATION_CREATED", "\"roomId\":" + roomId, 700) == null, "실패한 예약(409)은 알림이 오지 않음");
        close(board);
    }

    // ---------------- 7단계: 통계 ----------------
    static void stage7() throws Exception {
        title(7, "통계  /stats", "ReservationRepository(countByStartHour) · StatsService · StatsController · SecurityConfig");
        String period = "?from=2026-12-01&to=2026-12-03";
        expect(call("GET", "/stats/rooms" + period, kimToken, null), 403, "PERMISSION_DENIED", "USER 가 통계 → 403");
        Res rooms = call("GET", "/stats/rooms" + period, adminToken, null);
        expect(rooms, 200, "{\"roomId\":1,\"roomName\":\"스터디룸 A\",\"reservedCount\":4,\"canceledCount\":0,\"totalHours\":6}", "스터디룸 A: 예약 4건 · 6시간");
        check(rooms.body().indexOf("스터디룸 A") < rooms.body().indexOf("미디어실") && rooms.body().indexOf("스터디룸 A") >= 0, "이용 시간이 많은 방부터 (A 가 미디어실보다 앞)");
        expect(rooms, 200, "{\"roomId\":3,\"roomName\":\"스터디룸 C\",\"reservedCount\":1,\"canceledCount\":1,\"totalHours\":2}", "스터디룸 C: 취소 1건은 시간에 넣지 않음");
        expect(call("GET", "/stats/rooms?from=2026-12-01&to=2026-12-01", adminToken, null), 200, "{\"roomId\":6,\"roomName\":\"1인 집중실\",\"reservedCount\":0,\"canceledCount\":0,\"totalHours\":0}", "예약이 없는 방도 0 으로 나옴");
        Res hours = call("GET", "/stats/hours" + period, adminToken, null);
        check(hours.status() == 200 && hours.body().contains("\"data\":[{\"hour\":10,\"count\":6}"), "가장 붐비는 시작 시각: 10시 6건이 맨 앞");
        expect(call("GET", "/stats/rooms?from=2026-12-03&to=2026-12-01", adminToken, null), 400, "INVALID_PERIOD", "시작일이 종료일보다 늦음 → 400");
    }

    // ---------------- 8단계: 예약 변경 ----------------
    static void stage8() throws Exception {
        title(8, "예약 변경  PUT /reservations/{id}", "Reservation.change · ReservationService.change · ReservationController.change");
        Optional<Long> rid = number(call("POST", "/rooms", adminToken, room("변경점검-" + TAG, 4, "09:00", "18:00", "[]")), "roomId");
        if (rid.isEmpty()) { miss("점검용 방을 만들지 못했습니다 (2단계부터 확인)"); return; }
        long roomId = rid.get();
        Optional<Long> kimId = number(call("POST", "/reservations", kimToken, rsv(roomId, 2, DAY + "T10:00:00", DAY + "T12:00:00")), "reservationId");
        Optional<Long> leeId = number(call("POST", "/reservations", leeToken, rsv(roomId, 2, DAY + "T13:00:00", DAY + "T14:00:00")), "reservationId");
        if (kimId.isEmpty() || leeId.isEmpty()) { miss("점검용 예약을 만들지 못했습니다 (3단계부터 확인)"); return; }
        String path = "/reservations/" + kimId.get();
        expect(call("PUT", path, kimToken, change(3, DAY + "T10:00:00", DAY + "T11:00:00")), 200, "SUCCESS", "내 예약을 10~11시 · 3명으로 변경");
        expect(call("GET", path, kimToken, null), 200, "\"headCount\":3", "변경한 값이 상세에 보임");
        expect(call("PUT", path, kimToken, change(3, DAY + "T10:00:00", DAY + "T12:00:00")), 200, "SUCCESS", "원래 내 시간과 겹치게 늘려도 됨 (자기 자신은 뺌)");
        expect(call("PUT", path, kimToken, change(3, DAY + "T12:00:00", DAY + "T14:00:00")), 409, "RESERVATION_TIME_CONFLICT", "lee 의 13~14시와 겹치게 → 409");
        expect(call("PUT", path, kimToken, change(9, DAY + "T10:00:00", DAY + "T12:00:00")), 400, "OVER_CAPACITY", "정원을 넘게 → 400");
        expect(call("PUT", path, kimToken, change(3, DAY + "T17:00:00", DAY + "T19:00:00")), 400, "OUT_OF_OPEN_HOURS", "운영 시간 밖으로 → 400");
        expect(call("PUT", path, leeToken, change(2, DAY + "T15:00:00", DAY + "T16:00:00")), 403, "FORBIDDEN_ACCESS", "남의 예약 변경 → 403");
        call("PUT", path + "/cancel", kimToken, null);
        expect(call("PUT", path, kimToken, change(2, DAY + "T15:00:00", DAY + "T16:00:00")), 409, "ALREADY_CANCELED", "취소한 예약 변경 → 409");
        Board board = connect("/ws/board?token=" + kimToken);
        if (board != null) {
            call("PUT", "/reservations/" + leeId.get(), leeToken, change(2, DAY + "T15:00:00", DAY + "T16:00:00"));
            check(board.waitFor("RESERVATION_CHANGED", "\"reservationId\":" + leeId.get()) != null, "변경하면 화면에 RESERVATION_CHANGED 가 옴");
            close(board);
        }
    }

    // ---------------- 도우미 ----------------
    record Res(int status, String body) {}

    static Res call(String method, String path, String token, String json) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(BASE + path)).timeout(Duration.ofSeconds(10));
        if (token != null) b.header("Authorization", "Bearer " + token);
        if (json == null) b.method(method, HttpRequest.BodyPublishers.noBody());
        else b.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(json));
        HttpResponse<String> r = http.send(b.build(), HttpResponse.BodyHandlers.ofString());
        return new Res(r.statusCode(), r.body());
    }

    static boolean serverUp() {
        try {
            http.send(HttpRequest.newBuilder(URI.create(BASE + "/v3/api-docs")).build(), HttpResponse.BodyHandlers.discarding());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** WebSocket 연결 하나. 받은 메시지를 줄 세워 두고(waitFor) 기다렸다가 꺼내 본다 */
    static class Board implements WebSocket.Listener {
        final LinkedBlockingQueue<String> messages = new LinkedBlockingQueue<>();
        final StringBuilder part = new StringBuilder();
        WebSocket socket;

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            part.append(data);
            if (last) {
                messages.add(part.toString());
                part.setLength(0);
            }
            webSocket.request(1);
            return null;
        }

        String waitFor(String type, String contains) throws InterruptedException {
            return waitFor(type, contains, 3000);
        }

        /** type 과 contains 가 모두 들어 있는 메시지가 올 때까지 기다린다. 시간 안에 안 오면 null */
        String waitFor(String type, String contains, long millis) throws InterruptedException {
            long end = System.currentTimeMillis() + millis;
            while (System.currentTimeMillis() < end) {
                String m = messages.poll(Math.max(1, end - System.currentTimeMillis()), TimeUnit.MILLISECONDS);
                if (m != null && m.contains("\"type\":\"" + type + "\"") && m.contains(contains)) return m;
            }
            return null;
        }
    }

    /** 연결되면 Board, 거절되면 null */
    static Board connect(String path) {
        Board board = new Board();
        try {
            board.socket = http.newWebSocketBuilder().connectTimeout(Duration.ofSeconds(3))
                    .buildAsync(URI.create(WS + path), board).join();
            return board;
        } catch (Exception e) {
            return null;
        }
    }

    static void close(Board board) {
        if (board != null) board.socket.sendClose(WebSocket.NORMAL_CLOSURE, "done");
    }

    static String room(String name, int capacity, String open, String close, String facilityIds) {
        return "{\"name\":\"" + name + "\",\"capacity\":" + capacity + ",\"location\":\"점검동 1층\",\"description\":\"점검용\","
                + "\"openTime\":\"" + open + "\",\"closeTime\":\"" + close + "\",\"facilityIds\":" + facilityIds + "}";
    }

    static String rsv(long roomId, int head, String start, String end) {
        return "{\"roomId\":" + roomId + ",\"headCount\":" + head + ",\"purpose\":\"점검\",\"startAt\":\"" + start + "\",\"endAt\":\"" + end + "\"}";
    }

    static String change(int head, String start, String end) {
        return "{\"headCount\":" + head + ",\"purpose\":\"점검 변경\",\"startAt\":\"" + start + "\",\"endAt\":\"" + end + "\"}";
    }

    static String cond(String inside) {
        return "{\"searchTextData\":{" + inside + "}}";
    }

    static int count(String body, String piece) {
        int n = 0;
        for (int i = body.indexOf(piece); i >= 0; i = body.indexOf(piece, i + piece.length())) n++;
        return n;
    }

    static Optional<Long> number(Res r, String key) {
        Matcher m = Pattern.compile("\"" + key + "\":(\\d+)").matcher(r.body());
        return (r.status() == 200 && m.find()) ? Optional.of(Long.parseLong(m.group(1))) : Optional.empty();
    }

    static Optional<String> text(Res r, String key) {
        Matcher m = Pattern.compile("\"" + key + "\":\"([^\"]+)\"").matcher(r.body());
        return (r.status() == 200 && m.find()) ? Optional.of(m.group(1)) : Optional.empty();
    }

    static void title(int n, String name, String where) {
        System.out.println();
        System.out.println("[" + n + "단계] " + name);
        hint = where;
    }

    static void expect(Res r, int status, String contains, String what) {
        if (r.status() == status && r.body().contains(contains)) {
            check(true, what);
            return;
        }
        String body = r.body().length() > 150 ? r.body().substring(0, 150) + " (뒤는 줄임)" : r.body();
        check(false, what + "  |  기대 " + status + " (" + contains + "), 실제 " + r.status() + " " + body);
        if (r.body().contains("NOT_FOUND_ENDPOINT")) {
            System.out.println("       → 이 주소를 받는 Controller 메서드가 없습니다 (@RequestMapping·@GetMapping 주소 확인)");
        } else if (r.status() == 500) {
            System.out.println("       → 서버 Run 창의 [UnhandledException] 빨간 줄을 보세요");
        } else if (r.status() == 403 && status != 403) {
            System.out.println("       → SecurityConfig 의 주소별 권한 규칙을 확인하세요");
        }
    }

    static void check(boolean pass, String msg) {
        if (pass) { ok++; System.out.println("  [OK] " + msg); }
        else { fail++; System.out.println("  [X]  " + msg); System.out.println("       → 볼 곳: " + hint); }
    }

    static void miss(String msg) {
        fail++;
        System.out.println("  [X]  " + msg);
    }
}
