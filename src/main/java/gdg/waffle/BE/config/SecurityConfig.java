package gdg.waffle.BE.config;

import gdg.waffle.BE.common.jwt.JwtAuthenticationFilter;
import gdg.waffle.BE.common.jwt.JwtTokenManager;
import gdg.waffle.BE.login.repository.MemberRepository;
import gdg.waffle.BE.login.service.CustomUserDetails;
import gdg.waffle.BE.login.service.CustomUserDetailsService;
import gdg.waffle.BE.login.domain.Member.Status;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
// Spring Security 설정을 담당하는 클래스
public class SecurityConfig {
    private final JwtTokenManager jwtTokenManager;

    // HTTP 요청에 대한 보안 필터 체인 설정
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                // CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // CORS 설정 추가

                // 기본 HTTP Basic 인증 비활성화
                .httpBasic().disable()

                // CSRF 활성화 + 쿠키 기반 cSRF 토큰 사용
                .csrf(csrf -> csrf
                        // CSRF 활성화 + 쿠키 기반 토큰 저장소 사용
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        // 만약 특정 엔드포인트는 CSRF 제외하고 싶으면 여기에 ignoring 추가
                         .ignoringRequestMatchers("/auth/google/**", "/members/sign-in", "/members/sign-up")
                )

                // 세션을 쓰지 않고 JWT만 사용
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .addFilterBefore(new JwtAuthenticationFilter(jwtTokenManager),
                        UsernamePasswordAuthenticationFilter.class)

                // 인가 설정
                .authorizeHttpRequests(auth -> auth

                        // 인증 없이 접근 가능한 경로
                        .requestMatchers(
                                "/members/sign-up", "/members/sign-in", "/members/check-id", "/members/check-nick",
                                "/members/home", "/members/login",
                                "/auth/google", "/auth/google/callback",
                                "mailSend", "mailauthCheck",
                                "/swagger-ui/**", "/v3/api-docs/**", "/webjars/**", "/custom-api-docs/**", "/resources/**"
                        ).permitAll()

                        // 로그인한 사용자만 접근 가능
                        .requestMatchers(
                                "/members/me", "/members/logout", "/게시판 CRUD API"
                        ).authenticated()

                        // 상태 ACTIVE인 유저만 POST 가능 (기존 로직 그대로)
//                        .requestMatchers(HttpMethod.POST, "/게시판 CRUD API")
//                        .access((authentication, request) -> {
//                            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//                            if (principal instanceof CustomUserDetails userDetails) {
//                                return new AuthorizationDecision(userDetails.getStatus().equals(Status.ACTIVE));
//                            }
//                            return new AuthorizationDecision(false);
//                        })

                        // 관리자 전용 API
                        .requestMatchers("/게시판 CRUD API").hasRole("ADMIN")

                        // 이 외 모든 요청은 차단
                        .anyRequest().denyAll()
                )

                // 인증/인가 예외 처리
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler(accessDeniedHandler())
                )
                .build();
    }

    // CORS 설정 추가
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowCredentials(true);
        configuration.setAllowedOrigins(List.of("http://localhost:3000"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Authorization", "Set-Cookie"));
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, ex) -> {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");

            String msg = "권한이 없습니다.";
            if ("BLOCKED_ACCOUNT".equals(ex.getMessage())) {
                msg = "차단된 계정입니다.";
            }

            response.getWriter().write("{\"code\":\"ACCESS_DENIED\",\"message\":\"" + msg + "\"}");
        };
    }

    // 비밀번호 암호화를 위한 BCryptPasswordEncoder 빈 설정
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 사용자 정보를 조회하는 UserDetailsService 빈 설정
    @Bean
    public UserDetailsService userDetailsService(MemberRepository memberRepository) {
        return new CustomUserDetailsService(memberRepository);
    }

    // 인증 관리자(AuthenticationManager) 설정
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    // 인증 제공자(AuthenticationProvider) 설정
    @Bean
    public AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService, BCryptPasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }
}
