package kr.ac.kopo.studyroom.repository;

import kr.ac.kopo.studyroom.constant.ReservationStatus;
import kr.ac.kopo.studyroom.domain.Reservation;
import kr.ac.kopo.studyroom.dto.reservation.FindAllReservationResponseDto;
import kr.ac.kopo.studyroom.dto.stats.HourStatResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // 스터디룸 삭제 전 검사: 이 방에 예약 기록이 하나라도 있나 (room.roomId → Room_RoomId)
    boolean existsByRoom_RoomId(Long roomId);

    /**
     * 같은 방에 시간이 겹치는 "살아 있는" 예약이 있나.
     * 겹침 = 기존 시작 < 새 끝 AND 기존 끝 > 새 시작 (끝과 시작이 같으면 겹치지 않음)
     * exceptId: 예약을 변경할 때 자기 자신은 빼고 본다. 새 예약이면 0 을 넣는다 (0번 예약은 없으므로 아무것도 빠지지 않음)
     */
    @Query("""
            SELECT COUNT(r) > 0
            FROM Reservation r
            WHERE r.room.roomId = :roomId
              AND r.status = :status
              AND r.startAt < :endAt
              AND r.endAt > :startAt
              AND r.reservationId <> :exceptId
            """)
    boolean existsOverlap(
            @Param("roomId") Long roomId,
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt,
            @Param("status") ReservationStatus status,
            @Param("exceptId") Long exceptId);

    /**
     * 방 하나의 하루 예약 (시간표용). 그날 0시 ~ 다음날 0시와 겹치는 예약을 시작 순서로.
     * JOIN FETCH r.user: 예약자 이름을 쓸 것이므로 users 를 같이 읽어 온다 (나중에 한 건씩 따로 읽지 않게)
     */
    @Query("""
            SELECT r
            FROM Reservation r
            JOIN FETCH r.user
            WHERE r.room.roomId = :roomId
              AND r.status = :status
              AND r.startAt < :dayEnd
              AND r.endAt > :dayStart
            ORDER BY r.startAt
            """)
    List<Reservation> findDayReservations(
            @Param("roomId") Long roomId,
            @Param("status") ReservationStatus status,
            @Param("dayStart") LocalDateTime dayStart,
            @Param("dayEnd") LocalDateTime dayEnd);

    /**
     * 예약 목록 (검색 + 페이지).
     * 조건 값이 null 이면 그 조건은 건너뛴다: (:roomId IS NULL OR m.roomId = :roomId)
     * Pageable 을 넘기면 Spring Data 가 ORDER BY · LIMIT · OFFSET 을 붙이고, countQuery 로 전체 건수를 센다.
     */
    @Query(value = """
            SELECT new kr.ac.kopo.studyroom.dto.reservation.FindAllReservationResponseDto(
                       r.reservationId, m.roomId, m.name, u.name,
                       r.headCount, r.purpose, r.startAt, r.endAt, r.status)
            FROM Reservation r
            JOIN r.room m
            JOIN r.user u
            WHERE (:userId IS NULL OR u.userId = :userId)
              AND (:roomId IS NULL OR m.roomId = :roomId)
              AND (:status IS NULL OR r.status = :status)
              AND r.startAt >= :from
              AND r.startAt < :to
            """,
            countQuery = """
            SELECT COUNT(r)
            FROM Reservation r
            JOIN r.room m
            JOIN r.user u
            WHERE (:userId IS NULL OR u.userId = :userId)
              AND (:roomId IS NULL OR m.roomId = :roomId)
              AND (:status IS NULL OR r.status = :status)
              AND r.startAt >= :from
              AND r.startAt < :to
            """)
    Page<FindAllReservationResponseDto> findAllBySearchCondition(
            @Param("userId") Long userId,
            @Param("roomId") Long roomId,
            @Param("status") ReservationStatus status,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);

    /** 통계용: 기간 안에 시작한 예약 전부 (취소 포함). 방 이름을 쓸 것이므로 rooms 를 같이 읽는다 */
    @Query("""
            SELECT r
            FROM Reservation r
            JOIN FETCH r.room
            WHERE r.startAt >= :from
              AND r.startAt < :to
            """)
    List<Reservation> findAllForStats(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);

    /** 통계용: 시작 시각(시)별 예약 건수. 세는 일은 DB 가 한다 (GROUP BY) */
    @Query("""
            SELECT new kr.ac.kopo.studyroom.dto.stats.HourStatResponseDto(
                       HOUR(r.startAt), COUNT(r))
            FROM Reservation r
            WHERE r.status = :status
              AND r.startAt >= :from
              AND r.startAt < :to
            GROUP BY HOUR(r.startAt)
            ORDER BY COUNT(r) DESC, HOUR(r.startAt)
            """)
    List<HourStatResponseDto> countByStartHour(
            @Param("status") ReservationStatus status,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);
}
