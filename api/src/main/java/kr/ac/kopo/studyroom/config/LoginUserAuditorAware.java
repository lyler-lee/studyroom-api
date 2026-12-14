package kr.ac.kopo.studyroom.config;

import kr.ac.kopo.studyroom.jwt.JwtPrincipal;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/** @CreatedBy · @LastModifiedBy 에 들어갈 값: 지금 요청한 사람의 이메일 (로그인 전이면 비워 둠) */
public class LoginUserAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof JwtPrincipal principal)) {
            return Optional.empty();
        }
        return Optional.ofNullable(principal.getEmail());
    }
}
