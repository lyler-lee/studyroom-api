package kr.ac.kopo.studyroom.dto.reservation;

import kr.ac.kopo.studyroom.constant.ReservationStatus;
import kr.ac.kopo.studyroom.domain.Reservation;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class FindOneReservationResponseDto {
    private final Long reservationId;
    private final Long roomId;
    private final String roomName;
    private final Long userId;
    private final String reserverName;
    private final Integer headCount;
    private final String purpose;
    private final LocalDateTime startAt;
    private final LocalDateTime endAt;
    private final ReservationStatus status;
    private final LocalDateTime canceledAt;

    public FindOneReservationResponseDto(Reservation r) {
        this.reservationId = r.getReservationId();
        this.roomId = r.getRoom().getRoomId();
        this.roomName = r.getRoom().getName();       // LAZY 라서 여기서 rooms 를 읽는다
        this.userId = r.getUser().getUserId();
        this.reserverName = r.getUser().getName();
        this.headCount = r.getHeadCount();
        this.purpose = r.getPurpose();
        this.startAt = r.getStartAt();
        this.endAt = r.getEndAt();
        this.status = r.getStatus();
        this.canceledAt = r.getCanceledAt();
    }
}
