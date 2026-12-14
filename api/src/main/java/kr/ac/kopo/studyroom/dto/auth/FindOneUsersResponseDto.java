package kr.ac.kopo.studyroom.dto.auth;

import kr.ac.kopo.studyroom.domain.Users;
import lombok.Getter;

/** 내 정보 응답. 엔티티(Users)를 그대로 내보내지 않는다 — password 같은 칸이 응답에 섞이지 않게 */
@Getter
public class FindOneUsersResponseDto {
    private final Long userId;
    private final String email;
    private final String name;
    private final String role;

    public FindOneUsersResponseDto(Users user) {
        this.userId = user.getUserId();
        this.email = user.getEmail();
        this.name = user.getName();
        this.role = user.getRole().name();
    }
}
