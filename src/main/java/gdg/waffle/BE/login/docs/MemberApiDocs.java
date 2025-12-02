package gdg.waffle.BE.login.docs;

import gdg.waffle.BE.common.exception.ErrorResponse;
import gdg.waffle.BE.login.domain.request.SignInDto;
import gdg.waffle.BE.login.domain.request.SignUpDto;
import gdg.waffle.BE.login.domain.response.MemberProfileRes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;

@Tag(name = "MemberApiController", description = "유저 관련 API")
public interface MemberApiDocs {

    @Operation(
            summary = "아이디 중복 확인",
            description = "회원가입 시, 유저가 입력한 아이디가 중복되는지 확인합니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "중복 여부 반환 (true: 사용 가능, false: 중복됨)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Boolean.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "요청 파라미터 검증 실패",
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
    ResponseEntity<Boolean> checkId(
            @Parameter(description = "중복 확인할 로그인 아이디", example = "waffle_user01")
            String loginId
    );

    @Operation(
            summary = "닉네임 중복 확인",
            description = "회원가입 시, 유저가 입력한 닉네임이 중복되는지 확인합니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "중복 여부 반환 (true: 사용 가능, false: 중복됨)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Boolean.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "요청 파라미터 검증 실패",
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
    ResponseEntity<Boolean> checkNick(
            @Parameter(description = "중복 확인할 닉네임", example = "와플유저")
            String nickName
    );

    @Operation(
            summary = "유저 회원가입",
            description = "유저 정보를 입력받아 회원가입을 진행합니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "회원가입 성공",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "검증 실패 또는 비즈니스 예외 (이미 가입된 회원 등)",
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
    ResponseEntity<String> signUp(
            @Parameter(description = "회원가입 요청 정보")
            SignUpDto signUpDto
    );

    @Operation(
            summary = "일반 유저 로그인",
            description = "일반 유저의 로그인을 진행합니다. 성공 시 응답 헤더/쿠키 등에 JWT가 설정됩니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "로그인 성공",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = MemberProfileRes.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "검증 실패",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "아이디 또는 비밀번호 불일치",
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
    ResponseEntity<MemberProfileRes> signIn(
            @Parameter(description = "로그인 요청 정보")
            SignInDto signInDto,
            HttpServletResponse response
    );

    @Operation(
            summary = "유저 로그아웃",
            description = "유저의 로그아웃을 진행합니다. Access/Refresh 토큰을 모두 폐기합니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "로그아웃 완료",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "로그인 상태가 아님",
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
    ResponseEntity<?> logout(
            HttpServletRequest request,
            HttpServletResponse response
    );

    @Operation(
            summary = "로그인 상태 확인",
            description = "현재 로그인한 사용자의 정보를 검증하여 로그인 상태인지 확인합니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "로그인 상태 유지 중",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = MemberProfileRes.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "로그인 상태 아님 또는 토큰 만료",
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
    })default
    ResponseEntity<MemberProfileRes> getCurrentUser() {
        return getCurrentUser(null);
    }

    @Operation(
            summary = "로그인 상태 확인",
            description = "현재 로그인한 사용자의 정보를 검증하여 로그인 상태인지 확인합니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "로그인 상태 유지 중",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = MemberProfileRes.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "로그인 상태 아님 또는 토큰 만료",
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
    ResponseEntity<MemberProfileRes> getCurrentUser(HttpServletRequest request);

    @Operation(
            summary = "Refresh Token으로 Access Token 재발급",
            description = "Access Token이 만료된 경우, 유효한 Refresh Token을 사용해 새로운 Access Token을 재발급합니다."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "새로운 Access Token 발급 완료",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Refresh Token이 없거나 만료됨",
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
    ResponseEntity<String> refreshAccessToken(
            HttpServletRequest request,
            HttpServletResponse response
    );
}
