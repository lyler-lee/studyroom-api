package kr.ac.kopo.studyroom.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

/** rooms 테이블 한 행 = 스터디룸 하나 */
@Entity
@Table(name = "rooms")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Room extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private Long roomId;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(nullable = false)
    private Integer capacity;

    @Column(nullable = false, length = 100)
    private String location;

    @Column(length = 200)
    private String description;

    @Column(name = "open_time", nullable = false)
    private LocalTime openTime;

    @Column(name = "close_time", nullable = false)
    private LocalTime closeTime;

    /**
     * 이 방에 있는 시설들. 방 하나에 시설 여러 개, 시설 하나가 여러 방에 있으므로 다대다(N:M)다.
     * 가운데 표 room_facilities 는 엔티티를 따로 만들지 않고 JPA 가 관리한다.
     * Set: 같은 시설이 두 번 들어가지 않는다. LAZY: 시설을 실제로 쓸 때 읽는다.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "room_facilities",
            joinColumns = @JoinColumn(name = "room_id"),
            inverseJoinColumns = @JoinColumn(name = "facility_id"))
    @Builder.Default
    private Set<Facility> facilities = new HashSet<>();

    /**
     * 수정은 setter 대신 "의미 있는 이름의 메서드" 하나로 한다.
     * @Transactional 안에서 값만 바꾸면 끝날 때 JPA 가 바뀐 것을 알아채 UPDATE 를 보낸다 (변경 감지).
     */
    public void updateRoom(String name, Integer capacity, String location, String description,
                           LocalTime openTime, LocalTime closeTime, Set<Facility> facilities) {
        this.name = name;
        this.capacity = capacity;
        this.location = location;
        this.description = description;
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.facilities.clear();
        this.facilities.addAll(facilities);
    }

    /** 이 시간(시작~끝)이 운영 시간 안에 들어오나. 날짜가 넘어가는 예약은 받지 않는다 */
    public boolean isOpenDuring(LocalDateTime startAt, LocalDateTime endAt) {
        return startAt.toLocalDate().equals(endAt.toLocalDate())
                && !startAt.toLocalTime().isBefore(openTime)
                && !endAt.toLocalTime().isAfter(closeTime);
    }
}
