package kr.ac.kopo.studyroom.config;

import kr.ac.kopo.studyroom.jwt.JwtAccessDeniedHandler;
import kr.ac.kopo.studyroom.jwt.JwtAuthenticationEntryPoint;
import kr.ac.kopo.studyroom.jwt.JwtSecurityConfig;
import kr.ac.kopo.studyroom.jwt.JwtUtil;
import kr.ac.kopo.studyroom.jwt.SecurityPaths;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * 보안 설정 한 곳. "누가 어떤 주소에 들어올 수 있나"를 여기서 정한다.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;

    /** application.yml 의 app.cors-allowed-origins (쉼표로 나눈 주소들) */
    @Value("${app.cors-allowed-origins}")
    private List<String> corsAllowedOrigins;

    /** 비밀번호는 BCrypt 로 한 방향 암호화해서 저장한다 (원래 비밀번호로 되돌릴 수 없음) */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 토큰 방식이라 쿠키 기반 공격(CSRF) 방어가 필요 없다
                .csrf(csrf -> csrf.disable())
                // 다른 주소(웹 화면)에서 부르는 것 허락 — 아래 corsConfigurationSource 사용
                .cors(Customizer.withDefaults())
                // 서버가 로그인 상태를 기억하지 않는다 (세션 없음). 요청마다 토큰으로 확인
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 401·403 도 우리 JSON 모양으로
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                        .accessDeniedHandler(jwtAccessDeniedHandler))
                // 주소별 권한 규칙 — 위에서부터 먼저 맞는 규칙 하나만 적용된다
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(SecurityPaths.PUBLIC).permitAll()
                        // 스터디룸: 조회·검색은 로그인한 누구나, 등록·수정·삭제는 관리자만
                        .requestMatchers(HttpMethod.GET, "/rooms/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/rooms/search").authenticated()
                        .requestMatchers("/rooms/**").hasRole("ADMIN")
                        // 공지: 목록·상세는 누구나(로그인), 나머지는 관리자만
                        .requestMatchers(HttpMethod.POST, "/notices/list").authenticated()
                        .requestMatchers(HttpMethod.GET, "/notices/**").authenticated()
                        .requestMatchers("/notices", "/notices/**").hasRole("ADMIN")
                        // 통계: 관리자만
                        .requestMatchers("/stats/**").hasRole("ADMIN")
                        // 예약: 로그인한 누구나 (내 예약인지는 ReservationService 에서 검사)
                        .anyRequest().authenticated())
                // JwtExceptionHandlerFilter · JwtFilter 끼워 넣기
                .with(new JwtSecurityConfig(jwtUtil), Customizer.withDefaults());

        return http.build();
    }

    /** 웹 화면에서 이 API 를 부를 수 있게 허락. 허락할 주소는 설정값(app.cors-allowed-origins)에서 읽는다 */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(corsAllowedOrigins);
        configuration.addAllowedHeader("*");
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
