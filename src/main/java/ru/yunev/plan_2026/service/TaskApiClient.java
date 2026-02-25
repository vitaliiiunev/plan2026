package ru.yunev.plan_2026.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import ru.yunev.plan_2026.dto.TaskCreateRequest;
import ru.yunev.plan_2026.dto.TaskResponse;
import ru.yunev.plan_2026.model.TaskStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TaskApiClient {


    private final RestClient rest;
    private final String baseUrl;
    private final ObjectMapper objectMapper;

    public TaskApiClient(@Value("${app.api.base-url}") String baseUrl, ObjectMapper objectMapper) {
        this.baseUrl = baseUrl;
        this.objectMapper = objectMapper;
        this.rest = RestClient.create();
    }

    public void ensureUserExists(Long telegramId) {
        rest.get()
                .uri(baseUrl + "/users/me")
                .header("X-Telegram-Id", telegramId.toString())
                .retrieve()
                .toBodilessEntity();
    }

    public TaskResponse createTask(Long telegramId, String title) {
        TaskCreateRequest req = new TaskCreateRequest();
        req.setTitle(title);
        req.setDescription(null);
        req.setStatus(TaskStatus.NEW);

        return rest.post()
                .uri(baseUrl + "/tasks")
                .header("X-Telegram-Id", telegramId.toString())
                .body(req)
                .retrieve()
                .body(TaskResponse.class);
    }

    public List<TaskResponse> getTasks(Long telegramId) {
        String raw = rest.get()
                .uri(baseUrl + "/tasks?page=0&size=10&sort=createdAt,desc")
                .header("X-Telegram-Id", telegramId.toString())
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(raw);
            JsonNode content = root.get("content");

            List<TaskResponse> result = new ArrayList<>();
            if (content != null && content.isArray()) {
                for (JsonNode node : content) {
                    // node содержит поля id/title/description/status — ровно как твой JSON
                    result.add(objectMapper.treeToValue(node, TaskResponse.class));
                }
            }
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse /tasks response", e);
        }
    }

    public void markDone(Long telegramId, Long taskId) {
        rest.patch()
                .uri(baseUrl + "/tasks/" + taskId + "/status")
                .header("X-Telegram-Id", telegramId.toString())
                .body(Map.of("status", "DONE"))
                .retrieve()
                .toBodilessEntity();
    }

    public void clearDoneTasks(Long telegramId) {
        rest.delete()
                .uri(baseUrl + "/tasks/done")
                .header("X-Telegram-Id", telegramId.toString())
                .retrieve()
                .toBodilessEntity();
    }

    public List<TaskResponse> getTasksByStatus(Long telegramId, TaskStatus status) {
        String url = baseUrl + "/tasks?page=0&size=50&sort=createdAt,desc&status=" + status.name();
        return getTasksRaw(telegramId, url);
    }

    private List<TaskResponse> getTasksRaw(Long telegramId, String url) {
        String raw = rest.get()
                .uri(url)
                .header("X-Telegram-Id", telegramId.toString())
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(raw);
            JsonNode content = root.get("content");

            List<TaskResponse> result = new ArrayList<>();
            if (content != null && content.isArray()) {
                for (JsonNode node : content) {
                    result.add(objectMapper.treeToValue(node, TaskResponse.class));
                }
            }
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse /tasks response", e);
        }
    }

    public void deleteTask(Long telegramId, Long taskId) {
        rest.delete()
                .uri(baseUrl + "/tasks/" + taskId)
                .header("X-Telegram-Id", telegramId.toString())
                .retrieve()
                .toBodilessEntity();
    }

}
