package kr.ac.kopo.studyroom.constant;

/**
 * 사용자 권한. DB users.role 칸에 이름(ADMIN·USER)이 글자로 저장된다.
 * Spring Security 는 권한 이름 앞에 "ROLE_" 이 붙어 있어야 hasRole("ADMIN") 과 비교한다.
 */
public enum Role {
    ADMIN,  // 관리자: 방·공지 관리, 모든 예약 조회
    USER;   // 일반 사용자: 조회, 내 예약

    public String role() {
        return "ROLE_" + this.name();
    }
}
