package gdg.waffle.BE.common.jwt;

import gdg.waffle.BE.common.exception.BusinessException;
import gdg.waffle.BE.common.exception.ErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenManager jwtTokenManager;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String token = jwtTokenManager.getTokenFromCookie(request, "accessToken");

        // 토큰 없으면 인증 없이 통과
        if (token == null || token.isBlank()) {
            chain.doFilter(request, response);
            return;
        }



        try {
            // 1) 토큰 검증
            jwtTokenManager.validateToken(token);

            // 2) 사용자 식별
            String memberId = jwtTokenManager.getMemberId(token);

            // 3) ✅ 차단 체크 (Redis)
            if (jwtTokenManager.isBlocked(memberId)) {
                SecurityContextHolder.clearContext();

                // (선택) refresh 세션도 삭제해서 재발급 차단
                jwtTokenManager.deleteRefreshToken(memberId);

                // 쿠키도 만료시켜서 클라이언트가 "로그아웃된 것처럼" 동작하게 함
                jwtTokenManager.setCookie(response, "accessToken", null, 0);
                jwtTokenManager.setCookie(response, "refreshToken", null, 0);

                throw new AccessDeniedException("BLOCKED_ACCOUNT");
            }

            // 4) 권한 세팅
            String role = jwtTokenManager.getRole(token); // "ADMIN" or "USER"
            var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));

            var authentication = new UsernamePasswordAuthenticationToken(memberId, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            chain.doFilter(request, response);

        } catch (BusinessException e) {
            SecurityContextHolder.clearContext();
            chain.doFilter(request, response);
        }

    }
}
