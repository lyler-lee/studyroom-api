package kr.ac.kopo.studyroom.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger 화면 설정. 오른쪽 위 Authorize 버튼에 토큰을 넣으면 모든 요청에 Bearer 헤더가 붙는다 */
@Configuration
public class SwaggerConfig {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("스터디룸 예약 API")
                        .version("1.0")
                        .description("""
                                ## 인증
                                - `POST /auth/login` 으로 받은 `accessToken` 을 오른쪽 위 **Authorize** 에 넣습니다 (Bearer 없이 토큰만).
                                - 토큰 없이 쓸 수 있는 API: `/auth/login`, `/auth/signup`, Swagger

                                ## 공통 응답
                                - 성공: `{"status":"SUCCESS","code":200,"data":{"roomId":1}}`
                                - 실패: `{"status":"ERROR","code":404,"data":{"code":"NOT_FOUND_ROOM","ko":"스터디룸을 찾을 수 없습니다.","en":"Room not found.","detail":null}}`

                                ## 목록 API
                                - `POST /rooms/search?page=0&limit=10` + 본문 `{"sortData":{"key":"capacity","value":"desc"},"searchTextData":{"minCapacity":4}}`
                                - 응답 data: `{"result":[이번 페이지 목록],"total":전체건수}`
                                ## 실시간 (WebSocket)
                                - 현황판: `ws://localhost:8080/ws/board?token={accessToken}` (예약 생김·바뀜·취소, 재실 센서 값이 온다)
                                - 재실 센서: `ws://localhost:8080/ws/sensor?key={센서 열쇠}`
                                """))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME_NAME,
                        new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("로그인 응답의 accessToken 값")));
    }
}
