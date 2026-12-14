package kr.ac.kopo.studyroom.repository;

import kr.ac.kopo.studyroom.domain.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, Long> {

    // 메서드 이름만으로 SQL 이 만들어진다: SELECT * FROM users WHERE email = ?
    Optional<Users> findByEmail(String email);

    // SELECT COUNT(*) > 0 FROM users WHERE email = ?
    boolean existsByEmail(String email);
}
