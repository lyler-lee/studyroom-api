package kr.ac.kopo.studyroom.repository;

import kr.ac.kopo.studyroom.constant.ReservationStatus;
import kr.ac.kopo.studyroom.domain.Room;
import kr.ac.kopo.studyroom.dto.room.FindAllRoomResponseDto;
import kr.ac.kopo.studyroom.dto.room.RoomFacilityNameDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * JpaRepository<엔티티, id 타입> 을 상속하면 save · findById · findAll · delete 가 이미 들어 있다.
 * 그 밖의 조회는 ① 메서드 이름 규칙 또는 ② @Query(JPQL) 로 직접 쓴다.
 */
public interface RoomRepository extends JpaRepository<Room, Long> {

    // ① 메서드 이름 규칙
    boolean existsByName(String name);

    boolean existsByNameAndRoomIdNot(String name, Long roomId);

    // ② @Query (JPQL): 테이블·칼럼 이름이 아니라 "엔티티·필드 이름"으로 쓴다
    //    select new 로 필요한 칸만 골라 DTO 를 바로 만든다 (엔티티를 통째로 읽지 않음)
    @Query("""
            SELECT new kr.ac.kopo.studyroom.dto.room.FindAllRoomResponseDto(
                       r.roomId, r.name, r.capacity, r.location)
            FROM Room r
            ORDER BY r.roomId
            """)
    List<FindAllRoomResponseDto> findAllRoom();

    /**
     * 스터디룸 검색 (조건 + 페이지). 조건마다 "안 쓸 때의 값"을 Service 가 넣어 준다.
     *  keyword       빈 글자면 LIKE '%%' 라서 모든 방이 맞는다
     *  minCapacity   1 이면 모든 방이 맞는다
     *  facilityCount 0 이면 시설 조건을 건너뛴다. 아니면 "고른 시설 중 이 방에 있는 개수 = 고른 개수" 인 방만
     *  checkTime     false 면 시간 조건을 건너뛴다. true 면 운영 시간 안이고, 겹치는 예약이 없는 방만
     */
    @Query("""
            SELECT r
            FROM Room r
            WHERE (r.name LIKE CONCAT('%', :keyword, '%')
                   OR r.location LIKE CONCAT('%', :keyword, '%'))
              AND r.capacity >= :minCapacity
              AND (:facilityCount = 0
                   OR (SELECT COUNT(f) FROM r.facilities f
                       WHERE f.facilityId IN :facilityIds) = :facilityCount)
              AND (:checkTime = FALSE
                   OR (r.openTime <= :startTime
                       AND r.closeTime >= :endTime
                       AND NOT EXISTS (SELECT v.reservationId
                                       FROM Reservation v
                                       WHERE v.room = r
                                         AND v.status = :status
                                         AND v.startAt < :endAt
                                         AND v.endAt > :startAt)))
            """)
    Page<Room> search(
            @Param("keyword") String keyword,
            @Param("minCapacity") int minCapacity,
            @Param("facilityIds") List<Long> facilityIds,
            @Param("facilityCount") long facilityCount,
            @Param("checkTime") boolean checkTime,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt,
            @Param("status") ReservationStatus status,
            Pageable pageable);

    /** 여러 방의 시설 이름을 SQL 한 번으로 읽는다 (방마다 따로 읽으면 방 개수만큼 SQL 이 나간다) */
    @Query("""
            SELECT new kr.ac.kopo.studyroom.dto.room.RoomFacilityNameDto(r.roomId, f.name)
            FROM Room r
            JOIN r.facilities f
            WHERE r.roomId IN :roomIds
            ORDER BY r.roomId, f.facilityId
            """)
    List<RoomFacilityNameDto> findFacilityNames(@Param("roomIds") List<Long> roomIds);
}
