package ru.yunev.plan_2026.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.yunev.plan_2026.dto.TaskCreateRequest;
import ru.yunev.plan_2026.exception.GlobalExceptionHandler;
import ru.yunev.plan_2026.exception.TaskNotFoundException;
import ru.yunev.plan_2026.model.Task;
import ru.yunev.plan_2026.model.TaskStatus;
import ru.yunev.plan_2026.service.TaskService;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;


@Import(GlobalExceptionHandler.class)
@WebMvcTest(TaskControllers.class)
class TaskControllerWebMvcTest {

    private static final String TG_HEADER = "X-Telegram-Id";

    @Autowired
    MockMvc mvc;


    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    TaskService taskService;

    @Test
    void createTask_returns201_andTaskResponse() throws Exception {
        //arrange
        TaskCreateRequest req = new TaskCreateRequest();
        req.setTitle("Сделать Swagger");
        req.setDescription("Добавить документацию API");
        req.setStatus(TaskStatus.NEW);

        Task saved = new Task();
        saved.setId(5L);
        saved.setTitle(req.getTitle());
        saved.setDescription(req.getDescription());
        saved.setStatus(req.getStatus());

        given(taskService.save(anyLong(), any(Task.class))).willReturn(saved);

        // act + assert

        mvc.perform(post("/tasks")
                        .header(TG_HEADER, 111L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.title").value("Сделать Swagger"))
                .andExpect(jsonPath("$.description").value("Добавить документацию API"))
                .andExpect(jsonPath("$.status").value("NEW"));

        verify(taskService, times(1)).save(anyLong(), any(Task.class));
    }

    @Test
    void getTaskById_whenNotFound_returns404_andApiError() throws Exception {

        // arrange
        given(taskService.findById(anyLong(), eq(1L)))
                .willThrow(new TaskNotFoundException(1L));
        // act + assert
        mvc.perform(get("/tasks/1")
                        .header(TG_HEADER, 111L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Task with id 1 not found"))
                .andExpect(jsonPath("$.path").value("/tasks/1"))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(taskService, times(1)).findById(anyLong(), eq(1L));
    }
}
