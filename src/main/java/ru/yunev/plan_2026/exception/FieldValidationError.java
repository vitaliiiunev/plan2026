package ru.yunev.plan_2026.exception;

import io.swagger.v3.oas.annotations.media.Schema;

public class FieldValidationError {

    @Schema(example = "title")
    private String field;

    @Schema(example = "title must not be blank")
    private String message;

    public FieldValidationError(String field, String message) {
        this.field = field;
        this.message = message;
    }

    public String getField() {
        return field;
    }

    public String getMessage() {
        return message;
    }

}
