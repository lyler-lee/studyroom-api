package kr.ac.kopo.studyroom.dto.room;

import kr.ac.kopo.studyroom.domain.Reservation;

import java.time.LocalTime;

/**
 * 시간표의 한 칸 (한 시간).
 * reserved 가 false 면 빈 칸이라 reservationId·reserverName 은 null, mine 은 false 다.
 */
public record TimeSlotDto(
        LocalTime startTime,
        LocalTime endTime,
        boolean reserved,
        Long reservationId,
        String reserverName,
        boolean mine
) {
    /** 빈 칸 */
    public static TimeSlotDto empty(LocalTime startTime, LocalTime endTime) {
        return new TimeSlotDto(startTime, endTime, false, null, null, false);
    }

    /** 예약된 칸. mine: 지금 보고 있는 사람(userId)의 예약인가 */
    public static TimeSlotDto reserved(LocalTime startTime, LocalTime endTime,
                                       Reservation r, Long userId) {
        return new TimeSlotDto(startTime, endTime, true,
                r.getReservationId(), r.getUser().getName(), r.isOwnedBy(userId));
    }
}
