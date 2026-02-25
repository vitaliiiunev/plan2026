package ru.yunev.plan_2026.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yunev.plan_2026.model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByTelegramId(Long telegramId);
}
