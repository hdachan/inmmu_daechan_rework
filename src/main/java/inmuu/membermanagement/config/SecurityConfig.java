package inmuu.membermanagement.config;

import inmuu.membermanagement.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.RememberMeServices;
import org.springframework.security.web.authentication.rememberme.JdbcTokenRepositoryImpl;
import org.springframework.security.web.authentication.rememberme.PersistentTokenBasedRememberMeServices;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;

import javax.sql.DataSource;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final CustomLoginFailureHandler customLoginFailureHandler;
    private final CustomLoginSuccessHandler customLoginSuccessHandler;
    private final DataSource dataSource;

    public SecurityConfig(CustomUserDetailsService userDetailsService, CustomLoginFailureHandler customLoginFailureHandler,
                          CustomLoginSuccessHandler customLoginSuccessHandler,
                          DataSource dataSource) {
        this.userDetailsService = userDetailsService;
        this.customLoginFailureHandler = customLoginFailureHandler;
        this.customLoginSuccessHandler = customLoginSuccessHandler;
        this.dataSource = dataSource;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        //.requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll() // 정적 리소스 허용
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/manifest.json").permitAll()
                        //.requestMatchers("/login","/manager/users/userList", "/manager/addStaffForm","/manager/addStaff", "/manager/staffManageList").permitAll()
                        .requestMatchers("/login", "/admin/test/monthly-report", "/reservation/todayReservationView").permitAll()
                        .requestMatchers("/actuator/prometheus").permitAll()
                        .requestMatchers("/manager/**", "/manageInstructor/**").hasAnyRole("MANAGER","HEADOFFICE")
                        .requestMatchers("/instructor/**","/reservation/**" ,"/api/reservations/**").hasAnyRole("INSTRUCTOR", "MANAGER","HEADOFFICE", "RESERVATION", "GUEST")
                        .requestMatchers(HttpMethod.PATCH, "/user/**").authenticated()
                        .anyRequest().authenticated()
                )

                .formLogin(login -> login
                        .loginPage("/login")
                        .usernameParameter("loginId")   // 이 줄 추가!
                        .passwordParameter("password")
                        .successHandler(customLoginSuccessHandler)
                        .failureHandler(customLoginFailureHandler)
                        .permitAll()
                )
                .rememberMe(remember -> remember
                        .rememberMeServices(rememberMeServices())
                )
                .logout(logout -> logout.logoutUrl("/logout")
                .logoutSuccessUrl("/login")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                )
                .sessionManagement(session -> session
                        .maximumSessions(1) // 한 계정당 하나의 세션만 허용
                        .expiredUrl("/login?expired")
                );

        return http.build();
    }

    // PasswordEncoder 빈 설정
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // AuthenticationProvider를 명확하게 설정
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder()); // PasswordEncoder 적용
        return authProvider;
    }

    // AuthenticationManager 설정
    @Bean
    public AuthenticationManager authenticationManager() {
        return new ProviderManager(List.of(authenticationProvider()));
    }

    @Bean
    public PersistentTokenRepository persistentTokenRepository(){
        JdbcTokenRepositoryImpl repo = new JdbcTokenRepositoryImpl();
        repo.setDataSource(dataSource);
        return repo;
    }

    //PersistentTokenBasedRememberMeServices
    /*
    * DB에 저장된 토큰으로 관리하는 방식
    * 브라우저에 저장된 쿠키를 기반으로 사용자가 브라우저를 닫았다가 다시 열어도 로그인 상태를 유지하도록 해주는 클래스
    * PersistentLogin 방식: 단순 쿠키에 로그인 정보를 저장하는 대신, DB에 로그인 토큰을 저장하여 더 안전하게 관리
    * */


    @Bean
    public RememberMeServices rememberMeServices(){
        PersistentTokenBasedRememberMeServices services =
                new PersistentTokenBasedRememberMeServices(
                        "inmuu-remember-key",
                        userDetailsService,
                        persistentTokenRepository()
                );
        services.setAlwaysRemember(false); //체크된 경우에만 remember-me 동작
        services.setTokenValiditySeconds(604800);

        return services;
    }
}