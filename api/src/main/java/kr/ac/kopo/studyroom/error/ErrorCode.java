package kr.ac.kopo.studyroom.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 이 서비스의 모든 오류를 한 곳에 모은 목록.
 * 오류마다 HTTP 상태 코드와 화면에 보여 줄 문장(한국어·영어)을 정해 둔다.
 * 새 오류가 필요하면 여기에 한 줄 추가하고, Service 에서 throw new XxxException(ErrorCode.이름) 한다.
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // ── 공통 ──
    INVALID_REQUEST(400, "요청 값이 올바르지 않습니다.", "Invalid request."),
    NOT_FOUND_ENDPOINT(404, "없는 주소입니다.", "Endpoint not found."),
    METHOD_NOT_ALLOWED(405, "허용되지 않은 메서드입니다.", "Method not allowed."),
    DATA_INTEGRITY_VIOLATION(409, "다른 데이터가 사용 중이거나 중복된 값입니다.", "Data integrity violation."),
    SERVER_ERROR(500, "서버 오류가 발생했습니다.", "Server error."),

    // ── 인증·권한 (JWT) ──
    FAILURE_LOGIN(400, "이메일 또는 비밀번호가 맞지 않습니다.", "Invalid email or password."),
    DUPLICATED_EMAIL(409, "이미 가입된 이메일입니다.", "Email already exists."),
    NOT_FOUND_USER(404, "사용자를 찾을 수 없습니다.", "User not found."),
    FAILURE_JWT_VERIFIED(401, "로그인이 필요합니다.", "Authentication required."),
    INVALID_JWT(401, "올바르지 않은 토큰입니다.", "Invalid token."),
    JWT_EXPIRED(401, "토큰이 만료되었습니다. 다시 로그인하세요.", "Token expired."),
    PERMISSION_DENIED(403, "권한이 없습니다.", "Permission denied."),
    FORBIDDEN_ACCESS(403, "다른 사용자의 데이터입니다.", "Forbidden access."),

    // ── 스터디룸 ──
    NOT_FOUND_ROOM(404, "스터디룸을 찾을 수 없습니다.", "Room not found."),
    DUPLICATED_ROOM_NAME(409, "이미 있는 스터디룸 이름입니다.", "Room name already exists."),
    ROOM_IN_USE(409, "예약 기록이 있는 스터디룸은 삭제할 수 없습니다.", "Room has reservations."),
    NOT_FOUND_FACILITY(404, "없는 시설 번호가 들어 있습니다.", "Facility not found."),
    INVALID_OPEN_HOURS(400, "운영 시간은 정시 단위이고, 닫는 시각이 여는 시각보다 늦어야 합니다.", "Invalid open hours."),

    // ── 예약 ──
    NOT_FOUND_RESERVATION(404, "예약을 찾을 수 없습니다.", "Reservation not found."),
    INVALID_RESERVATION_TIME(400, "종료 시각은 시작 시각보다 늦어야 합니다.", "End time must be after start time."),
    INVALID_TIME_UNIT(400, "예약은 정시(00분) 단위로만 할 수 있습니다.", "Time must be on the hour."),
    OUT_OF_OPEN_HOURS(400, "스터디룸 운영 시간 밖입니다.", "Outside of open hours."),
    OVER_CAPACITY(400, "인원이 스터디룸 정원을 넘습니다.", "Head count exceeds capacity."),
    RESERVATION_TIME_CONFLICT(409, "그 시간에는 이미 예약이 있습니다.", "Time slot already reserved."),
    ALREADY_CANCELED(409, "이미 취소된 예약입니다.", "Reservation already canceled."),

    // ── 공지 ──
    NOT_FOUND_NOTICE(404, "공지를 찾을 수 없습니다.", "Notice not found."),

    // ── 통계 ──
    INVALID_PERIOD(400, "시작일이 종료일보다 늦습니다.", "Start date is after end date.");

    private final int status;
    private final String ko;
    private final String en;

    /** 응답 JSON 의 code 칸에 나가는 값 (enum 이름 그대로) */
    public String getCode() {
        return name();
    }
}
