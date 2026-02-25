package ru.yunev.plan_2026.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.yunev.plan_2026.model.Task;
import ru.yunev.plan_2026.model.TaskStatus;
import ru.yunev.plan_2026.model.User;

import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findByStatus(TaskStatus status, Pageable pageable);
    Page<Task> findAllByUser(User user, Pageable pageable);
    Page<Task> findAllByUserAndStatus(User user, TaskStatus status, Pageable pageable);
    Optional<Task> findByIdAndUser(Long id, User user);
    void deleteByUserAndStatus(User user, TaskStatus status);

}
