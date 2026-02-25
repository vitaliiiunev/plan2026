package ru.yunev.plan_2026.controller;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.yunev.plan_2026.dto.*;
import ru.yunev.plan_2026.exception.ApiError;
import ru.yunev.plan_2026.model.TaskStatus;
import ru.yunev.plan_2026.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.util.List;

@Tag(name = "Tasks", description = "CRUD операции с задачами")
@RestController
@RequestMapping("/tasks")
public class TaskControllers {

    private final TaskService taskService;

    @Autowired
    public TaskControllers(TaskService taskService) {
        this.taskService = taskService;
    }

    @Operation(summary = "Get all tasks")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of tasks",
            content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = org.springframework.data.domain.Page.class)))


    })
    @GetMapping()
    public ResponseEntity<Page<TaskResponse>> getTasks(
            @RequestHeader("X-Telegram-Id") Long telegramId,
            @RequestParam(required = false) TaskStatus status,
            @ParameterObject
            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable) {

        return ResponseEntity.ok(taskService.findAll(telegramId, status, pageable));
    }

    @Operation(summary = "Get task by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Task found"),
            @ApiResponse(responseCode = "404", description = "Task not found", content = @Content(
                    mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            )
    })
    @GetMapping("/{id}")
    public TaskResponse getTaskById(@RequestHeader("X-Telegram-Id") Long telegramId , @PathVariable("id") Long id) {
        return TaskMapper.toResponse(taskService.findById(telegramId, id));
    }

    @Operation(summary = "Create task")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Task created"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content(
                    mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            )
    })
    @PostMapping()
    public ResponseEntity<TaskResponse> save(
            @RequestHeader("X-Telegram-Id") Long telegramId,
            @Valid @RequestBody TaskCreateRequest req) {
        var body =  TaskMapper.toResponse(taskService.save(telegramId, TaskMapper.toEntity(req)));
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @Operation(summary = "Update task (title, description, status)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Task updated", content = @Content(
                    mediaType = "application/json", schema = @Schema(implementation = TaskResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content(
                    mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Task not found", content = @Content(
                    mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> update(
            @RequestHeader("X-Telegram-Id") Long telegramId,
            @PathVariable("id") Long id,
            @Valid @RequestBody TaskUpdateRequest req) {
        var body = TaskMapper.toResponse(taskService.update(telegramId, id, req));
        return ResponseEntity.ok(body);
    }

    @Operation(summary = "Update task status")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Status updated", content = @Content),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Task not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(
            @RequestHeader("X-Telegram-Id") Long telegramId,
            @PathVariable("id") Long id,
            @Valid @RequestBody TaskStatusUpdateRequest status) {
        taskService.updateStatus(telegramId, id, status.getStatus());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete task by id")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Task deleted", content = @Content),
            @ApiResponse(responseCode = "404", description = "Task not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader("X-Telegram-Id") Long telegramId,
            @PathVariable("id") Long id) {
        taskService.delete(telegramId, id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/done")
    public ResponseEntity<Void> deleteDoneTasks(
            @RequestHeader("X-Telegram-Id") Long telegramId) {
        taskService.deleteDoneTasks(telegramId);
        return ResponseEntity.noContent().build();
    }
}
