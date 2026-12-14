package kr.ac.kopo.studyroom.socket;

import kr.ac.kopo.studyroom.constant.BoardMessageType;
import kr.ac.kopo.studyroom.domain.Reservation;

import java.time.LocalDateTime;

/**
 * "예약에 무슨 일이 생겼다"는 사실 한 건. ReservationService 가 발행하고, 듣고 싶은 쪽이 받아서 쓴다.
 * 발행하는 쪽은 누가 듣는지 모른다 (지금은 BoardEventListener 가 듣고 화면에 방송한다).
 */
public record ReservationEvent(
        BoardMessageType type,
        Long reservationId,
        Long roomId,
        String roomName,
        String reserverName,
        String purpose,
        LocalDateTime startAt,
        LocalDateTime endAt
) {
    public static ReservationEvent of(BoardMessageType type, Reservation r) {
        return new ReservationEvent(type, r.getReservationId(),
                r.getRoom().getRoomId(), r.getRoom().getName(), r.getUser().getName(),
                r.getPurpose(), r.getStartAt(), r.getEndAt());
    }
}
