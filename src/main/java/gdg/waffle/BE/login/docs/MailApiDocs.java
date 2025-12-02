package gdg.waffle.BE.login.docs;

import gdg.waffle.BE.common.exception.ErrorResponse;
import gdg.waffle.BE.login.domain.request.EmailCheckDto;
import gdg.waffle.BE.login.domain.request.EmailRequestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.http.ResponseEntity;

@Tag(name = "MailController", description = "이메일 인증 관련 API")
public interface MailApiDocs {

    @Operation(
            summary = "이메일 인증번호 발송",
            description = "회원가입 전에 이메일로 인증번호를 발송합니다. 이미 가입된 이메일이면 예외가 발생합니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "인증번호 발송 성공",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "이메일 형식 오류 또는 검증 실패",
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
    ResponseEntity<String> mailSend(
            @Parameter(description = "인증번호를 발송할 이메일 주소", required = true)
            EmailRequestDto emailDto
    );

    @Operation(
            summary = "이메일 인증번호 검증",
            description = "사용자가 입력한 인증번호가 이메일로 발송된 번호와 일치하는지 검증합니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "이메일 인증 완료",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "이메일/인증번호 형식 오류 또는 검증 실패",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "인증번호 불일치 또는 만료",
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
    ResponseEntity<String> authCheck(
            @Parameter(description = "이메일 + 인증번호 정보", required = true)
            EmailCheckDto emailCheckDto
    );
}
