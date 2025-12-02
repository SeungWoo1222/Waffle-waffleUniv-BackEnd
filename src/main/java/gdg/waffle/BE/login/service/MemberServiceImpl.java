package gdg.waffle.BE.login.service;

import gdg.waffle.BE.common.exception.BusinessException;
import gdg.waffle.BE.common.exception.ErrorCode;
import gdg.waffle.BE.common.jwt.JwtTokenManager;
import gdg.waffle.BE.login.domain.request.Member;
import gdg.waffle.BE.login.domain.request.SignInDto;
import gdg.waffle.BE.login.domain.request.SignUpDto;
import gdg.waffle.BE.login.domain.response.MemberProfileRes;
import gdg.waffle.BE.login.repository.MemberRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
// 회원 관련 비즈니스 로직을 처리하는 서비스 클래스
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository; // 회원 정보를 다루는 JPA Repository
    private final AuthenticationManager authenticationManager; // Spring Security 인증 관리자
    private final JwtTokenManager jwtTokenManager; // JWT 발급 및 관리
    private final PasswordEncoder passwordEncoder; // 비밀번호 암호화 및 검증

    // 로그인
    @Transactional
    @Override
    public MemberProfileRes signIn(SignInDto signInDto, HttpServletResponse response) {

        // 아이디로 회원 조회, 없으면 예외 발생
        Member member = memberRepository.findByLoginId(signInDto.getLoginId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        // 비밀번호 검증
        if (!passwordEncoder.matches(signInDto.getPassword(), member.getPassword())) {
            throw new BusinessException(ErrorCode.AUTH_INVALID_CREDENTIALS);
        }
        // AuthenticationToken 생성
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(signInDto.getLoginId(), signInDto.getPassword());

        // 인증 수행 (검증)
        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        // JWT 발급 후 쿠키에 저장
        jwtTokenManager.generateTokenAndSetCookie(response, authentication);

        return MemberProfileRes.from(member);
    }

    // 일반유저 회원가입
    @Transactional
    @Override
    public void signUp(SignUpDto signUpDto) {
        // 아이디와 이메일 중복 확인
        if (memberRepository.existsByLoginId(signUpDto.getLoginId()) ||
                memberRepository.findByEmail(signUpDto.getEmail()).isPresent()) {
            throw new BusinessException(ErrorCode.MEMBER_ALREADY_EXISTS);
        }

        // Password 암호화
        String encodedPassword = passwordEncoder.encode(signUpDto.getPassword());

            memberRepository.save(signUpDto.toEntity(encodedPassword));
    }

    // 로그아웃 (Refresh Token 삭제 + 쿠키 삭제)
    @Transactional
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        // RT 삭제
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        jwtTokenManager.deleteRefreshToken(username);

        // 쿠키 삭제
        jwtTokenManager.setCookie(response, "accessToken", null, 0);
        jwtTokenManager.setCookie(response, "refreshToken", null, 0);
    }

    // Refresh Token을 이용한 Access Token 재발급
    @Transactional
    public void refreshAccessToken(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = jwtTokenManager.getTokenFromCookie(request, "refreshToken");

        if (refreshToken == null) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_NULL);
        }

        String username = jwtTokenManager.validateAndGetUsernameFromRefreshToken(refreshToken);

        // 새 Access Token 및 Refresh Token 생성
        Map<String, String> newTokens = jwtTokenManager.generateTokens(username);

        // Redis에 새로운 Refresh Token 저장
        jwtTokenManager.storeRefreshToken(username, newTokens.get("refreshToken"));

        // 새 토큰을 쿠키에 저장
        jwtTokenManager.setCookie(
                response,
                "accessToken",
                newTokens.get("accessToken"),
                (int) (jwtTokenManager.getAccessTokenExpirationMillis() / 1000) // 초 단위
        );

        jwtTokenManager.setCookie(
                response,
                "refreshToken",
                newTokens.get("refreshToken"),
                (int) (jwtTokenManager.getRefreshTokenExpirationMillis() / 1000) // 초 단위
        );
    }

    // 아이디 중복 확인
    @Transactional
    @Override
    public boolean checkId(String loginId) {
        return memberRepository.existsByLoginId(loginId);
    }

    // 닉네임 중복 확인
    @Transactional
    @Override
    public boolean checkNick(String nickName) {
        return memberRepository.existsByNickName(nickName);
    }

    // 이메일 중복 확인
    @Transactional
    @Override
    public boolean checkEmail(String email) {
        return memberRepository.existsByEmail(email);
    }

    // 로그인한 유저의 토큰이 유효한지 검사
    public MemberProfileRes getCurrentUser(HttpServletRequest request) {
        String accessToken = jwtTokenManager.getTokenFromCookie(request, "accessToken");
        if (accessToken == null) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID); // 또는 TOKEN_MISSING
        }

        Claims claims = jwtTokenManager.parseToken(accessToken);
        Long memberId = Long.valueOf(claims.getSubject());

        Member member = memberRepository.findById(memberId)
                .orElseThrow(()-> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        jwtTokenManager.validateToken(accessToken);

        return MemberProfileRes.from(member);
    }
}