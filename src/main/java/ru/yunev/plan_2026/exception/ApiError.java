package ru.yunev.plan_2026.exception;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

public class ApiError {
    @Schema(example = "400")
    private int status;

    @Schema(example = "Bad Request")
    private String error;

    @Schema(example = "Validation failed")
    private String message;

    @Schema(example = "/tasks")
    private String path;

    @Schema(example = "2026-01-21T12:54:36.016")
    private LocalDateTime timestamp;

    @Schema(description = "Список ошибок по полям (только для валидации)")
    private List<FieldValidationError> fieldErrors;

    public ApiError(int status, String error, String message, String path, LocalDateTime timestamp) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.timestamp = timestamp;
    }

    public ApiError(int status, String error, String message, String path, LocalDateTime timestamp, List<FieldValidationError> fieldErrors) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.timestamp = timestamp;
        this.fieldErrors = fieldErrors;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public List<FieldValidationError> getFieldErrors() {
        return fieldErrors;
    }
}
