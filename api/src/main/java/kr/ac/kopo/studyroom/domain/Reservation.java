package kr.ac.kopo.studyroom.domain;

import jakarta.persistence.*;
import kr.ac.kopo.studyroom.constant.ReservationStatus;
import lombok.*;

import java.time.Duration;
import java.time.LocalDateTime;

/** reservations 테이블 한 행 = 예약 한 건. 어느 방(room)을 누가(user) 예약했는지 FK 로 연결 */
@Entity
@Table(name = "reservations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Reservation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Long reservationId;

    // LAZY: 예약을 읽을 때 방은 바로 읽지 않고, room.getName() 처럼 실제로 쓸 때 읽는다
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @Column(name = "head_count", nullable = false)
    private Integer headCount;

    @Column(nullable = false, length = 100)
    private String purpose;

    @Column(name = "start_at", nullable = false)
    private LocalDateTime startAt;

    @Column(name = "end_at", nullable = false)
    private LocalDateTime endAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @Column(name = "canceled_at")
    private LocalDateTime canceledAt;

    public boolean isCanceled() {
        return status == ReservationStatus.CANCELED;
    }

    public boolean isOwnedBy(Long userId) {
        return user.getUserId().equals(userId);
    }

    /** 이 예약이 주어진 시간(from~to)과 겹치나. 끝과 시작이 같으면 겹치지 않는다 */
    public boolean overlaps(LocalDateTime from, LocalDateTime to) {
        return startAt.isBefore(to) && endAt.isAfter(from);
    }

    /** 예약한 시간 (시간 단위). 10:00~12:00 이면 2 */
    public long hours() {
        return Duration.between(startAt, endAt).toHours();
    }

    /** 변경: 방은 그대로 두고 인원·시간·목적만 바꾼다 */
    public void change(Integer headCount, String purpose,
                       LocalDateTime startAt, LocalDateTime endAt) {
        this.headCount = headCount;
        this.purpose = purpose;
        this.startAt = startAt;
        this.endAt = endAt;
    }

    /** 취소: 행을 지우지 않고 상태와 시각만 바꾼다 */
    public void cancel() {
        this.status = ReservationStatus.CANCELED;
        this.canceledAt = LocalDateTime.now();
    }
}
