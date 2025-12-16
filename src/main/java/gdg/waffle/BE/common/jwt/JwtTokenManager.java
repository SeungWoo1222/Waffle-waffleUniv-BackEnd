package gdg.waffle.BE.common.jwt;

import gdg.waffle.BE.common.exception.BusinessException;
import gdg.waffle.BE.common.exception.ErrorCode;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

// JWT 토큰 관리 클래스: JWT 생성, 검증, 저장, 삭제 및 Redis와의 연동을 담당
@Slf4j
@Component
public class JwtTokenManager {
    private final Key key;
    private final StringRedisTemplate redisTemplate;

    // 전역변수 - Access Token과 Refresh Token의 만료 시간 설정
    private static final long ACCESS_TOKEN_EXPIRATION = 1800000; // 30분
    private static final long REFRESH_TOKEN_EXPIRATION = 86400000; // 24시간
    private static final String REFRESH_TOKEN_PREFIX = "refreshToken:";
    private static final String BLOCKED_PREFIX = "blocked:";


    // application.yml에서 JWT 비밀키를 가져와 Key 객체로 변환
    public JwtTokenManager(@Value("${jwt.secret}") String secretKey, StringRedisTemplate redisTemplate) {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.redisTemplate = redisTemplate;
    }

    // JWT 발급 & HTTP-Only 쿠키 저장 (AccessToken + RefreshToken)
//    public void generateTokenAndSetCookie(HttpServletResponse response, Authentication authentication) {
//        Long userId = authentication.getPrincipal().getJwt.getUserId();
//
//        // Access Token & Refresh Token 생성
//        Map<String, String> tokens = generateTokens(userId);
//        log.info("tokens 생성 : {}", tokens);
//
//        // Refresh Token을 Redis에 저장
//        storeRefreshToken(userId, tokens.get("refreshToken"));
//
//        // HTTP-Only 쿠키 설정 (보안 강화)
//        setCookie(response, "accessToken", tokens.get("accessToken"), (int) (ACCESS_TOKEN_EXPIRATION / 1000));
//        setCookie(response, "refreshToken", tokens.get("refreshToken"), (int) (REFRESH_TOKEN_EXPIRATION / 1000));
//
//        log.info("AccessToken 발급 성공: {}", tokens.get("accessToken"));
//        log.info("RefreshToken 발급 성공: {}", tokens.get("refreshToken"));
//    }

    public void generateTokenAndSetCookie(HttpServletResponse response, Long mId, String role) {
        String memberId = String.valueOf(mId);
        Map<String, String> tokens = generateTokens(memberId, role);
        storeRefreshToken(memberId, tokens.get("refreshToken"));
        setCookie(response, "accessToken", tokens.get("accessToken"), (int) (ACCESS_TOKEN_EXPIRATION / 1000));
        setCookie(response, "refreshToken", tokens.get("refreshToken"), (int) (REFRESH_TOKEN_EXPIRATION / 1000));
    }


    // AccessToken, RefreshToken 생성
    public Map<String, String> generateTokens(String memberId, String role) {
            long now = System.currentTimeMillis();

            Map<String, String> tokens = new HashMap<>();
            tokens.put("accessToken", createToken(memberId, role, now, ACCESS_TOKEN_EXPIRATION));
            tokens.put("refreshToken", createToken(memberId, role, now, REFRESH_TOKEN_EXPIRATION));

            return tokens;
    }

    // JWT 토큰 생성
    private String createToken(String memberId, String role, long now, long expirationTime) {
        return Jwts.builder()
                .setSubject(memberId)    // memberId(String)
                .claim("role", role)
                .setIssuedAt(new Date(now))   // 발급 일자
                .setExpiration(new Date(now + expirationTime))   // 만료 일자
                .signWith(key, SignatureAlgorithm.HS256)   // 서명
                .compact();
    }

    // Refresh Token을 Redis에 저장
    public void storeRefreshToken(String memberId, String refreshToken) {
        redisTemplate.opsForValue().set(
                REFRESH_TOKEN_PREFIX + memberId,
                refreshToken,
                REFRESH_TOKEN_EXPIRATION,
                TimeUnit.MILLISECONDS);
    }

    // Redis에서 Refresh Token 검증
    public boolean validateRefreshToken(String memberId, String refreshToken) {
        String storedToken = redisTemplate.opsForValue().get(REFRESH_TOKEN_PREFIX + memberId);

        // Redis에 저장된 값이 없거나 다르면 실패
        if (storedToken == null || !storedToken.equals(refreshToken)) {
            return false;
        }

        // Refresh Token 자체가 유효한지 확인
        validateToken(refreshToken);

        return true;
    }

    // 로그아웃 시 Refresh Token 삭제 (Redis에서 제거)
    public void deleteRefreshToken(String memberId) {
        redisTemplate.delete(REFRESH_TOKEN_PREFIX + memberId);
    }

    // 쿠키에서 JWT 추출
    public String getTokenFromCookie(HttpServletRequest request, String tokenName) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (tokenName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }

        return null;
    }

    // 토큰 파싱 + 클레임 추출
    public Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException | IllegalArgumentException e) {
            // 만료, 위조, 형식오류 등
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }
    }

    // JWT 토큰이 유효한지 검증
    public void validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
        } catch (ExpiredJwtException e) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }
    }

    // JWT에서 사용자명 추출
    public String getMemberId(String token) {
        return parseToken(token).getSubject();
    }

    public String validateAndGetMemberIdFromRefreshToken(String refreshToken) {
        try {
            String memberId = getMemberId(refreshToken);
            if (!validateRefreshToken(memberId, refreshToken)) {
                throw new BusinessException(ErrorCode.TOKEN_INVALID);
            }
            return memberId;
        } catch (JwtException e) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }
    }

    // 차단 여부 확인 (키가 존재하면 차단)
    public boolean isBlocked(String memberId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(BLOCKED_PREFIX + memberId));
    }

    // 차단
    public void blockUser(String memberId) {
        redisTemplate.opsForValue().set(BLOCKED_PREFIX + memberId, "1");
    }

    // 차단 해제
    public void unblockUser(String memberId) {
        redisTemplate.delete(BLOCKED_PREFIX + memberId);
    }

    // HTTP-Only 쿠키 설정 메서드 (보안 강화)
    public void setCookie(HttpServletResponse response, String name, String value, int maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true); // 로컬이라 false, 개발환경에선 true로 설정
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);
        response.addCookie(cookie);
    }

    public long getAccessTokenExpirationMillis() {
        return ACCESS_TOKEN_EXPIRATION;
    }

    public long getRefreshTokenExpirationMillis() {
        return REFRESH_TOKEN_EXPIRATION;
    }

    public String getRole(String token) {
        return parseToken(token).get("role", String.class);
    }
}