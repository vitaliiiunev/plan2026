package ru.yunev.plan_2026.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yunev.plan_2026.model.User;
import ru.yunev.plan_2026.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User getOrCreateByTelegramId(Long telegramId) {

        if (telegramId == null) {
            throw new IllegalArgumentException("Telegram id is null");
        }

        return userRepository.findByTelegramId(telegramId)
                .orElseGet(() -> userRepository.save(buildNewUser(telegramId)));
    }

    private User buildNewUser(Long telegramId) {
        User user = new User();
        user.setTelegramId(telegramId);
        return user;
    }
}
