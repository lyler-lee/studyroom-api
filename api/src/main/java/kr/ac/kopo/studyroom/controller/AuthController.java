package kr.ac.kopo.studyroom.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kr.ac.kopo.studyroom.dto.auth.*;
import kr.ac.kopo.studyroom.jwt.JwtPrincipal;
import kr.ac.kopo.studyroom.service.AuthService;
import kr.ac.kopo.studyroom.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "인증 (Auth)", description = "회원가입 · 로그인(JWT 발급) · 내 정보")
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "회원가입", description = "일반 사용자(USER)로 가입합니다. **인증 불필요**")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "data: { userId }"),
            @ApiResponse(responseCode = "400", description = "입력 오류 (이메일 형식, 비밀번호 8자 미만 등)"),
            @ApiResponse(responseCode = "409", description = "DUPLICATED_EMAIL")
    })
    @SecurityRequirements            // Swagger 에서 이 API 는 자물쇠(토큰) 없이 표시
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequestDto request) {
        return ResponseUtil.SUCCESS(authService.signup(request));
    }

    @Operation(summary = "로그인", description = """
            이메일·비밀번호가 맞으면 JWT 를 발급합니다. **인증 불필요**

            받은 `accessToken` 을 이후 요청 헤더에 `Authorization: Bearer {accessToken}` 으로 넣습니다.
            """)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "data: { accessToken, expiresInSeconds }"),
            @ApiResponse(responseCode = "400", description = "FAILURE_LOGIN (이메일 없음·비밀번호 틀림을 구분하지 않음)")
    })
    @SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginUserRequestDto request) {
        return ResponseUtil.SUCCESS(authService.login(request));
    }

    @Operation(summary = "내 정보", description = "토큰의 userId 로 내 정보를 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "data: { userId, email, name, role }"),
            @ApiResponse(responseCode = "401", description = "토큰 없음·만료·변조")
    })
    @GetMapping("/user-info")
    public ResponseEntity<?> userInfo(
            @AuthenticationPrincipal JwtPrincipal loginUser) {
        return ResponseUtil.SUCCESS(
                authService.findOneUser(loginUser.getUserId()));
    }
}
