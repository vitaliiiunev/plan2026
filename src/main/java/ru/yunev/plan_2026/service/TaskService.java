package ru.yunev.plan_2026.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yunev.plan_2026.dto.TaskMapper;
import ru.yunev.plan_2026.dto.TaskResponse;
import ru.yunev.plan_2026.dto.TaskUpdateRequest;
import ru.yunev.plan_2026.exception.TaskNotFoundException;
import ru.yunev.plan_2026.model.Task;
import ru.yunev.plan_2026.model.TaskStatus;
import ru.yunev.plan_2026.model.User;
import ru.yunev.plan_2026.repository.TaskRepository;


@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;


    public TaskService(TaskRepository taskRepository, UserService userService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    private void requireTelegramId(Long telegramId) {
        if (telegramId == null) {
            throw new IllegalArgumentException("X-Telegram-Id header is required");
        }
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> findAll(Long telegramId, TaskStatus status, Pageable pageable) {
        requireTelegramId(telegramId);

        User user = userService.getOrCreateByTelegramId(telegramId);
        Page<Task> page = (status == null)
                ? taskRepository.findAllByUser(user, pageable)
                : taskRepository.findAllByUserAndStatus(user, status, pageable);
        return page.map(TaskMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Task findById(Long telegramId, Long id) {
        requireTelegramId(telegramId);

        User user = userService.getOrCreateByTelegramId(telegramId);
        return taskRepository.findByIdAndUser(id, user).orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Transactional
    public Task save(Long telegramId, Task task) {
        requireTelegramId(telegramId);

        User user = userService.getOrCreateByTelegramId(telegramId);
        task.setUser(user);
        return taskRepository.save(task);
    }

    @Transactional
    public Task update(Long telegramId, Long id, TaskUpdateRequest req) {
        requireTelegramId(telegramId);

        Task existing = findById(telegramId, id);
        TaskMapper.applyUpdate(existing, req);
        return existing;
    }

    @Transactional
    public void delete(Long telegramId , Long id) {
        requireTelegramId(telegramId);

        Task existing = findById(telegramId, id);
        taskRepository.delete(existing);
    }

    @Transactional
    public void updateStatus(Long telegramId, Long id, TaskStatus status) {
        requireTelegramId(telegramId);

        Task task = findById(telegramId, id);
        task.setStatus(status);
    }

    @Transactional
    public void deleteDoneTasks(Long telegramId) {
        User user = userService.getOrCreateByTelegramId(telegramId);
        taskRepository.deleteByUserAndStatus(user, TaskStatus.DONE);
    }

}
