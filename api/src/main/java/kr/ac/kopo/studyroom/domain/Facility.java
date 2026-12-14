package kr.ac.kopo.studyroom.domain;

import jakarta.persistence.*;
import lombok.*;

/** facilities 테이블 한 행 = 시설 종류 하나 (화이트보드, 모니터 등) */
@Entity
@Table(name = "facilities")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Facility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "facility_id")
    private Long facilityId;

    @Column(nullable = false, unique = true, length = 30)
    private String name;
}
