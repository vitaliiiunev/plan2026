package ru.yunev.plan_2026.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import ru.yunev.plan_2026.model.TaskStatus;

public class TaskStatusUpdateRequest {

    @Schema(example = "DONE", description = "New status of the task")
    @NotNull(message = "status must not be null")
    private TaskStatus status;

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
