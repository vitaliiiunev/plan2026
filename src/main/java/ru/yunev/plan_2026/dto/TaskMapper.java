package ru.yunev.plan_2026.dto;

import ru.yunev.plan_2026.model.Task;

public class TaskMapper {
    private TaskMapper() {}

    public static Task toEntity(TaskCreateRequest req) {
        Task task = new Task();
        task.setTitle(req.getTitle());
        task.setDescription(req.getDescription());
        task.setStatus(req.getStatus());
        return task;
    }

    public static TaskResponse toResponse(Task task) {
        TaskResponse dto = new TaskResponse();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        return dto;
    }

    public static void applyUpdate(Task task, TaskUpdateRequest req) {
        task.setTitle(req.getTitle());
        task.setDescription(req.getDescription());
        task.setStatus(req.getStatus());
    }
}
