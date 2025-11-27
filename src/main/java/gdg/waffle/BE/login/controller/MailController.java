package gdg.waffle.BE.login.controller;

import gdg.waffle.BE.common.exception.BusinessException;
import gdg.waffle.BE.common.exception.ErrorCode;
import gdg.waffle.BE.login.domain.EmailCheckDto;
import gdg.waffle.BE.login.domain.EmailRequestDto;
import gdg.waffle.BE.login.domain.MemberDto;
import gdg.waffle.BE.login.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.hibernate.annotations.Check;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import gdg.waffle.BE.login.service.MailSendService;


@Slf4j
@RestController
@RequiredArgsConstructor
public class MailController {
    private final MailSendService mailService;
    private final MemberService memberService;

    @PostMapping("/mailSend")
    public ResponseEntity<String> mailSend(@RequestBody @Valid EmailRequestDto emailDto) {

        // 이미 가입된 이메일이면 비즈니스 예외
        if (memberService.checkEmail(emailDto.getEmail())) {
            throw new BusinessException(ErrorCode.MEMBER_ALREADY_EXISTS);
        }

        mailService.joinEmail(emailDto.getEmail());
        return ResponseEntity.ok("✅ 인증번호가 이메일로 발송되었습니다.");
    }

    @PostMapping("/mailauthCheck")
    public ResponseEntity<String> AuthCheck(@RequestBody @Valid EmailCheckDto emailCheckDto) {

        if (!mailService.CheckAuthNum(emailCheckDto.getEmail(), emailCheckDto.getAuthNum())) {
            throw new BusinessException(ErrorCode.EMAIL_AUTH_FAILED);
        }
        return ResponseEntity.ok("이메일 인증이 완료되었습니다.");
    }
}