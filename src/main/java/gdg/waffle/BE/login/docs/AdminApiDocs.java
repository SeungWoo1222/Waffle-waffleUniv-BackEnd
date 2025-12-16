package gdg.waffle.BE.login.docs;

import gdg.waffle.BE.common.exception.ErrorResponse;
import gdg.waffle.BE.common.jwt.JwtTokenManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "AdminApiController", description = "관리자 전용 API")
public interface AdminApiDocs {

    @Operation(
            summary = "관리자 테스트 페이지",
            description = "관리자만 접근 가능한 테스트용 엔드포인트입니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "정상적으로 관리자 전용 페이지 응답",
                    content = @Content(
                            mediaType = "text/plain",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "인증 실패 (JWT 없음/만료 등)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "권한 없음 (ADMIN 권한 필요)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "서버 내부 오류",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    ResponseEntity<String> block(@RequestParam String username);

    @Operation(
            summary = "관리자 테스트 페이지",
            description = "관리자만 접근 가능한 테스트용 엔드포인트입니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "정상적으로 관리자 전용 페이지 응답",
                    content = @Content(
                            mediaType = "text/plain",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "인증 실패 (JWT 없음/만료 등)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "권한 없음 (ADMIN 권한 필요)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "서버 내부 오류",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    ResponseEntity<String> unblock(@RequestParam String username);
}
