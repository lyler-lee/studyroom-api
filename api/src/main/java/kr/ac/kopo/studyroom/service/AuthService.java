package kr.ac.kopo.studyroom.service;

import kr.ac.kopo.studyroom.constant.Role;
import kr.ac.kopo.studyroom.domain.Users;
import kr.ac.kopo.studyroom.dto.auth.*;
import kr.ac.kopo.studyroom.error.ErrorCode;
import kr.ac.kopo.studyroom.error.exception.AuthException;
import kr.ac.kopo.studyroom.error.exception.UserException;
import kr.ac.kopo.studyroom.jwt.JwtPrincipal;
import kr.ac.kopo.studyroom.jwt.JwtUtil;
import kr.ac.kopo.studyroom.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)   // 기본은 읽기 전용, 저장하는 메서드에만 @Transactional 을 다시 붙인다
public class AuthService {

    private final UsersRepository usersRepository;
    private final BCryptPasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    /** 회원가입: 일반 사용자(USER)로만 만든다. 비밀번호는 BCrypt 로 바꿔 저장 */
    @Transactional
    public SignupResponseDto signup(SignupRequestDto request) {
        if (usersRepository.existsByEmail(request.email())) {
            throw new UserException(ErrorCode.DUPLICATED_EMAIL);
        }
        Users user = Users.builder()
                .email(request.email())
                .password(encoder.encode(request.password()))
                .name(request.name())
                .role(Role.USER)
                .build();
        usersRepository.save(user);
        return new SignupResponseDto(user.getUserId());
    }

    /**
     * 로그인: 이메일로 찾고 → 비밀번호 비교 → 토큰 발급.
     * "이메일이 없음"과 "비밀번호 틀림"을 같은 오류로 응답한다 — 어느 이메일이 가입돼 있는지 알려 주지 않으려고.
     */
    public LoginUserResponseDto login(LoginUserRequestDto request) {
        Users user = usersRepository.findByEmail(request.email()).orElse(null);
        if (user == null || !encoder.matches(request.password(), user.getPassword())) {
            throw new AuthException(ErrorCode.FAILURE_LOGIN);
        }
        JwtPrincipal principal = new JwtPrincipal(
                user.getUserId(), user.getEmail(), user.getRole().name());
        String accessToken = jwtUtil.createToken(principal);
        log.info("로그인 | userId={}, role={}", user.getUserId(), user.getRole());
        return new LoginUserResponseDto(accessToken, jwtUtil.getAccessTokenValidityInSeconds());
    }

    public FindOneUsersResponseDto findOneUser(Long userId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new UserException(ErrorCode.NOT_FOUND_USER));
        return new FindOneUsersResponseDto(user);
    }
}
