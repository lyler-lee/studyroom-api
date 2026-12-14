package kr.ac.kopo.studyroom.jwt;

import org.springframework.util.AntPathMatcher;

import java.util.Arrays;

/**
 * 토큰 없이 들어올 수 있는 주소 목록.
 * SecurityConfig(permitAll) 와 JwtFilter(토큰 검사 생략)가 같은 목록을 쓴다.
 * 두 곳에 따로 적으면 한쪽만 고쳐서 "열어 뒀는데 토큰을 요구"하는 일이 생기므로 여기서만 관리한다.
 */
public final class SecurityPaths {

    public static final String[] PUBLIC = {
            "/auth/login",
            "/auth/signup",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs",
            "/v3/api-docs/**",
            // WebSocket 연결 주소. 브라우저 WebSocket 은 Authorization 헤더를 못 붙이므로
            // 여기서는 열어 두고, 연결할 때 SocketAuthInterceptor 가 주소의 token·key 를 직접 검사한다
            "/ws/**",
    };

    private static final AntPathMatcher MATCHER = new AntPathMatcher();

    private SecurityPaths() {
    }

    public static boolean isPublic(String requestURI) {
        return Arrays.stream(PUBLIC).anyMatch(pattern -> MATCHER.match(pattern, requestURI));
    }
}
