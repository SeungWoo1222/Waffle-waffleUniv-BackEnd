package gdg.waffle.BE.common.exception;

import org.springframework.validation.BindingResult;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public record ErrorResponse(
        String code,
        String message,
        int status,
        String path,
        LocalDateTime timestamp,
        List<ValidationError> errors
) {

    // errors 없는 기본 에러 응답
    public static ErrorResponse of(ErrorCode errorCode, String path) {
        return new ErrorResponse(
                errorCode.getCode(),
                errorCode.getMessage(),
                errorCode.getStatus().value(),
                path,
                LocalDateTime.now(),
                Collections.emptyList()
        );
    }

    // 검증 에러 리스트까지 포함하는 응답
    public static ErrorResponse of(ErrorCode errorCode, String path, List<ValidationError> errors) {
        return new ErrorResponse(
                errorCode.getCode(),
                errorCode.getMessage(),
                errorCode.getStatus().value(),
                path,
                LocalDateTime.now(),
                errors
        );
    }

    // BindingResult -> ValidationError 리스트로 변환
    public static List<ValidationError> fromBindingResult(BindingResult bindingResult) {
        return bindingResult.getFieldErrors()
                .stream()
                .map(ValidationError::from)
                .toList();
    }

    // 필드 단위 검증 에러
    public record ValidationError(
            String field,
            String value,
            String reason
    ) {
        public static ValidationError from(org.springframework.validation.FieldError fieldError) {
            String rejectedValue = fieldError.getRejectedValue() == null
                    ? ""
                    : fieldError.getRejectedValue().toString();

            return new ValidationError(
                    fieldError.getField(),
                    rejectedValue,
                    fieldError.getDefaultMessage()
            );
        }
    }
}