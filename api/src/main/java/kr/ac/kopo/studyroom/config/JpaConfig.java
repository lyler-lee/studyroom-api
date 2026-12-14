package kr.ac.kopo.studyroom.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * JPA Auditing 켜기: 엔티티를 저장·수정할 때 created_at/updated_at/created_by/updated_by 를 자동으로 채운다.
 * "누가"는 auditorAware() 가 알려 준다 (로그인한 사람의 이메일).
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {

    @Bean
    public AuditorAware<String> auditorAware() {
        return new LoginUserAuditorAware();
    }
}
