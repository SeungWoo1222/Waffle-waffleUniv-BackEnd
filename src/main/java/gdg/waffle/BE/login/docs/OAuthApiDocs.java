package gdg.waffle.BE.login.docs;

import gdg.waffle.BE.common.exception.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.view.RedirectView;

import jakarta.servlet.http.HttpServletResponse;

@Tag(name = "OAuthController", description = "소셜 로그인 관련 API")
public interface OAuthApiDocs {

    @Operation(
            summary = "Google 로그인 페이지로 리다이렉트",
            description = "Google OAuth 로그인 페이지로 리다이렉트합니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "302",
                    description = "Google 로그인 페이지로 리다이렉트",
                    content = @Content(
                            mediaType = "text/plain",
                            schema = @Schema(implementation = Void.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Google OAuth URL 생성 실패 등 서버 내부 오류",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )    })
    ResponseEntity<?> redirectToGoogleLogin();

    @Operation(
            summary = "Google OAuth 콜백 처리 및 JWT 발급",
            description = "Google OAuth 콜백 코드를 받아 인증을 수행하고, JWT 발급 후 홈 화면으로 리다이렉트합니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "302",
                    description = "인증 성공 후 앱의 홈 화면으로 리다이렉트",
                    content = @Content(
                            mediaType = "text/plain",
                            schema = @Schema(implementation = Void.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "잘못된 auth code 또는 요청",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Google 인증 실패",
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
    RedirectView handleGoogleCallback(
            @Parameter(description = "Google OAuth에서 전달된 인가 코드", required = true)
            String authCode,
            HttpServletResponse response
    );
}
