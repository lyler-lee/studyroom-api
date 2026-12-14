package kr.ac.kopo.studyroom.domain;

import jakarta.persistence.*;
import kr.ac.kopo.studyroom.constant.Role;
import lombok.*;

/** users 테이블 한 행 = 회원 한 명 */
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)   // JPA 가 객체를 만들 때 쓰는 빈 생성자 (밖에서는 못 씀)
@AllArgsConstructor
@Builder
public class Users extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // id 는 DB 가 1, 2, 3 순서로 만들어 준다
    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 100)
    private String password;   // BCrypt 로 암호화된 값

    @Column(nullable = false, length = 30)
    private String name;

    @Enumerated(EnumType.STRING)   // DB 에 숫자(0,1)가 아니라 이름("ADMIN")으로 저장
    @Column(nullable = false, length = 20)
    private Role role;
}
