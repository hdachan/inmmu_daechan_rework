package inmuu.membermanagement.config;

import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Profile("prod")
@Configuration
public class ActuatorSecurityConfig {

    /**
     * Actuator 전용 SecurityFilterChain.
     * @Order(Ordered.HIGHEST_PRECEDENCE) 또는 @Order(1) 을 주어
     * 기본 필터 체인보다 먼저 적용되도록 합니다.
     */
    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public SecurityFilterChain actuatorSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                // Actuator 엔드포인트만 매칭
                .securityMatcher(EndpointRequest.toAnyEndpoint())
                // 매칭된 요청은 ACTUATOR 권한이 있어야 함
                .authorizeHttpRequests(authz -> authz
                        .anyRequest().hasRole("HEADOFFICE")
                )
                // HTTP Basic 인증 사용
                .httpBasic(Customizer.withDefaults())
                // CSRF 비활성화: actuator 엔드포인트는 주로 GET/POST(health,info)· 관리용이므로
                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
