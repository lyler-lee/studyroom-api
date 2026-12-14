package kr.ac.kopo.studyroom.dto.reservation;

import kr.ac.kopo.studyroom.constant.ReservationStatus;

import java.time.LocalDateTime;

/** 목록 한 줄. @Query "select new" 로 방 이름·예약자 이름을 JOIN 해서 바로 만든다 */
public record FindAllReservationResponseDto(
        Long reservationId,
        Long roomId,
        String roomName,
        String reserverName,
        Integer headCount,
        String purpose,
        LocalDateTime startAt,
        LocalDateTime endAt,
        ReservationStatus status
) {}
