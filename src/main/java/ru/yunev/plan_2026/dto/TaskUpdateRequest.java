package ru.yunev.plan_2026.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.yunev.plan_2026.model.TaskStatus;

public class TaskUpdateRequest {

    @Schema(example = "Обновленный title")
    @NotBlank(message = "title must not be blank")
    private String title;

    @Schema(example = "Обновленное описание")
    private String description;

    @Schema(example = "IN_PROGRESS")
    @NotNull(message = "status must not be null")
    private TaskStatus status;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
}
