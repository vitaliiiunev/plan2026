package ru.yunev.plan_2026.bot;

import org.springframework.stereotype.Component;
import ru.yunev.plan_2026.dto.TaskResponse;
import ru.yunev.plan_2026.model.TaskStatus;

import java.util.List;

@Component
public class BotMessageFormatter {

    // ===== START =====
    public String welcome() {
        return """
                👋 Привет! Я бот задач.
                
                Доступно:
                🆕 New — создать задачу
                📋 Tasks — список задач
                ✅ Done — завершить задачу
                🗑 Delete — удалить задачу
                🧹 Clear — очистить выполненные
                """;
    }

    // ===== EMPTY LIST =====
    public String emptyTasks() {
        return """
                📭 У тебя пока нет задач.
                
                ✍️ Нажми 🆕 New чтобы создать первую.
                """;
    }

    // ===== FULL TASK LIST =====
    public String taskList(List<TaskResponse> tasks) {

        if (tasks == null || tasks.isEmpty()) {
            return emptyTasks();
        }

        StringBuilder sb = new StringBuilder("📋 Твои задачи:\n\n");

        for (int i = 0; i < tasks.size(); i++) {
            TaskResponse t = tasks.get(i);

            String checkbox = (t.getStatus() == TaskStatus.DONE)
                    ? "✅"
                    : "⬜️";

            sb.append(i + 1)
                    .append(". ")
                    .append(checkbox)
                    .append(" ")
                    .append(t.getTitle())
                    .append("\n");
        }

        return sb.toString();
    }

    // ===== NEW =====
    public String askNewTask() {
        return """
                ✍️ Напиши текст задачи одним сообщением.
                
                Отмена: /cancel
                """;
    }

    public String taskCreated(String title) {
        return "✍️ Задача создана: " + title;
    }

    // ===== DONE =====
    public String askPickTaskToDone() {
        return "Выбери задачу, которую хочешь завершить:";
    }

    public String confirmDone(String title) {
        return "Завершить задачу:\n\n\"" + title + "\" ?";
    }

    public String doneSuccess(String title) {
        return "✅ Готово! Задача \"" + title + "\" отмечена выполненной.";
    }

    // ===== DELETE =====
    public String askPickTaskToDelete() {
        return "Выбери задачу для удаления:";
    }

    public String confirmDelete(String title) {
        return "Удалить задачу:\n\n\"" + title + "\" ?";
    }

    public String deleteSuccess() {
        return "🗑 Задача удалена.";
    }

    // ===== CLEAR =====
    public String confirmClear() {
        return """
                🧹 Удалить ВСЕ выполненные задачи?
                """;
    }

    public String clearSuccess() {
        return "🧹 Выполненные задачи удалены.";
    }

    // ===== GENERIC =====
    public String unknownCommand() {
        return "🤷‍♂️ Не понял команду.";
    }

    public String error() {
        return "😕 Произошла ошибка.";
    }
}
