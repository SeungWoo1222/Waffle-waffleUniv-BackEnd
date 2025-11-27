package gdg.waffle.BE.common.exception;

import com.google.api.Http;
import org.springframework.http.HttpStatus;

public enum ErrorCode {
    // === AUTH ===
    AUTH_INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "AUTH-001", "아이디 또는 비밀번호가 올바르지 않습니다."),
    AUTH_ACCESS_DENIED(HttpStatus.FORBIDDEN, "AUTH-002", "접근 권한이 없습니다."),

    // == GOOGLE AUTH ===
    OAUTH_LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "OAUTH-001", "아이디 또는 비밀번호가 올바르지 않습니다."),

    // === TOKEN ===
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "TOKEN-001", "만료된 토큰입니다."),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "TOKEN-002", "유효하지 않은 토큰입니다."),
    TOKEN_MALFORMED(HttpStatus.UNAUTHORIZED, "TOKEN-003", "형식이 올바르지 않은 토큰입니다."),
    REFRESH_TOKEN_NULL(HttpStatus.UNAUTHORIZED, "TOKEN-004", "Refresh 토큰이 존재하지 않습니다."),
    REFRESH_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "TOKEN-005", "유효하지 않은 Refresh 토큰입니다."),


    // === MEMBER ===
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "MEMBER-001", "존재하지 않는 회원입니다."),
    MEMBER_ALREADY_EXISTS(HttpStatus.CONFLICT, "MEMBER-002", "이미 존재하는 회원입니다."),

    // === EMAIL ===
    EMAIL_AUTH_FAILED(HttpStatus.BAD_REQUEST, "EMAIL-001", "인증번호 인증 실패입니다."),
    EMAIL_SEND_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "EMAIL-002", "이메일 인증 실패입니다."),

    // === COMMON ===
    INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "COMMON-001", "잘못된 요청입니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON-999", "서버 에러가 발생했습니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;

    ErrorCode(HttpStatus status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
