package gdg.waffle.BE.login.controller;

import gdg.waffle.BE.common.jwt.JwtTokenManager;
import gdg.waffle.BE.login.docs.AdminApiDocs;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
// 관리자 전용 API를 제공하는 컨트롤러
public class AdminController implements AdminApiDocs {
    private final JwtTokenManager jwtTokenManager;

    // 예: /admin/block?username=abc
    @PostMapping("/block")
    public ResponseEntity<String> block(@RequestParam String username) {
        jwtTokenManager.blockUser(username);
        jwtTokenManager.deleteRefreshToken(username); // 재발급도 끊기
        return ResponseEntity.ok("차단 완료");
    }

    @PostMapping("/unblock")
    public ResponseEntity<String> unblock(@RequestParam String username) {
        jwtTokenManager.unblockUser(username);
        return ResponseEntity.ok("차단 해제 완료");
    }
}
