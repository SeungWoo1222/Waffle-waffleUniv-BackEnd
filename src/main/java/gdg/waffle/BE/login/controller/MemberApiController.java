package gdg.waffle.BE.login.controller;

import gdg.waffle.BE.login.docs.MemberApiDocs;
import gdg.waffle.BE.login.domain.request.SignInDto;
import gdg.waffle.BE.login.domain.request.SignUpDto;
import gdg.waffle.BE.login.domain.response.MemberProfileRes;
import gdg.waffle.BE.login.service.MemberService;
import gdg.waffle.BE.login.validation.ValidationSequence;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController // REST API 컨트롤러로 설정
@RequiredArgsConstructor // 생성자 주입을 위한 Lombok 어노테이션
@CrossOrigin(origins = "http://localhost:3000") // CORS 허용 추가
@RequestMapping("/members")
// 유저 관련 API를 제공하는 컨트롤러
public class MemberApiController implements MemberApiDocs {
    private final MemberService memberService;

    // 아이디 중복 확인
    @Override
    @GetMapping("/check-id")
    public ResponseEntity<Boolean> checkId(@RequestParam @NotBlank(message = "아이디를 입력해주세요.") String loginId) {
        if (memberService.checkId(loginId)) {
            return ResponseEntity.ok(false);
        }
        return ResponseEntity.ok(true);
    }

    //닉네임 중복 확인
    @Override
    @GetMapping("/check-nick")
    public ResponseEntity<Boolean> checkNick(@RequestParam @NotBlank(message = "닉네임을 입력해주세요.") String nickName) {
        if (memberService.checkNick(nickName)) {
            return ResponseEntity.ok(false);
        }
        return ResponseEntity.ok(true);
    }

    // 회원가입
    @Override
    @PostMapping("/sign-up")
    public ResponseEntity<String> signUp(@RequestBody @Validated(ValidationSequence.class) SignUpDto signUpDto) {
        memberService.signUp(signUpDto);
        return ResponseEntity.ok("회원가입이 완료되었습니다.");
    }

    // 일반 유저 로그인
    @Override
    @PostMapping("/sign-in")
    public ResponseEntity<MemberProfileRes> signIn(@RequestBody @Valid SignInDto signInDto, HttpServletResponse response) {
        return ResponseEntity.ok(memberService.signIn(signInDto, response));
    }

    // 로그아웃
    @Override
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        memberService.logout(request, response);
        return ResponseEntity.ok("로그아웃 완료");
    }

    // 로그인 상태 확인 API
    @Override
    @GetMapping("/me")
    public ResponseEntity<MemberProfileRes> getCurrentUser(HttpServletRequest request) {
        return ResponseEntity.ok(memberService.getCurrentUser(request));
    }

    // Refresh Token으로 Access Token 재발급
    @Override
    @PostMapping("/refresh-token")
    public ResponseEntity<String> refreshAccessToken(HttpServletRequest request, HttpServletResponse response) {
        memberService.refreshAccessToken(request, response);
        return ResponseEntity.ok("새로운 Access Token 발급 완료");
    }
}