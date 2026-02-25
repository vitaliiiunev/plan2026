package ru.yunev.plan_2026.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.yunev.plan_2026.model.TaskStatus;

public class TaskCreateRequest {

    @Schema(example = "Сделать Swagger", description = "Короткий заголовок задачи")
    @NotBlank(message = "title must not be blank")
    private String title;

    @Schema(example = "Добавить документацию API", description = "Описание задачи")
    private String description;

    @Schema(example = "NEW", description = "Статус задачи")
    @NotNull(message = "status must not be null")
    private TaskStatus status;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
