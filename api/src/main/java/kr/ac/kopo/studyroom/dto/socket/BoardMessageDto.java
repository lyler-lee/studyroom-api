package kr.ac.kopo.studyroom.dto.socket;

import kr.ac.kopo.studyroom.constant.BoardMessageType;

import java.time.LocalDateTime;

/**
 * 실시간 현황판으로 화면에 보내는 메시지 한 건.
 * { "type": "RESERVATION_CREATED", "roomId": 1, "data": { 종류마다 다른 내용 }, "sentAt": "2026-12-01 09:00:00" }
 * T 자리에 종류마다 다른 내용이 들어간다 (예약이면 ReservationEvent, 센서면 OccupancyDto).
 */
public record BoardMessageDto<T>(BoardMessageType type, Long roomId, T data, LocalDateTime sentAt) {

    public static <T> BoardMessageDto<T> of(BoardMessageType type, Long roomId, T data) {
        return new BoardMessageDto<>(type, roomId, data, LocalDateTime.now());
    }
}
