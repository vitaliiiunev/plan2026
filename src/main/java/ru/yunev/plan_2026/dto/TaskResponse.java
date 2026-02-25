package ru.yunev.plan_2026.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.yunev.plan_2026.model.TaskStatus;

import java.time.LocalDateTime;

public class TaskResponse {
    @Schema(example = "5")
    private Long id;

    @Schema(example = "Вторая задача")
    private String title;

    @Schema(example = "Тест ради теста")
    private String description;

    @Schema(example = "NEW")
    private TaskStatus status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
