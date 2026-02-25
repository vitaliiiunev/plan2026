package ru.yunev.plan_2026.bot;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.BotSession;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.AfterBotRegistration;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.yunev.plan_2026.config.TelegramBotProperties;
import ru.yunev.plan_2026.dto.TaskResponse;
import ru.yunev.plan_2026.model.TaskStatus;
import ru.yunev.plan_2026.service.TaskApiClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TelegramBot implements SpringLongPollingBot, LongPollingSingleThreadUpdateConsumer {


    private final TelegramBotProperties properties;
    private final TelegramClient telegramClient;
    private final TaskApiClient taskApiClient;
    private final BotKeyboardFactory keyboards;
    private final BotMessageFormatter formatter;

    // запасной текстовый режим: /done 2 после /tasks
    private final Map<Long, List<TaskResponse>> lastShownTasks = new ConcurrentHashMap<>();

    // для inline done/delete: чтобы красиво показывать название в confirm
    private final Map<Long, Map<Long, String>> taskTitlesByChat = new ConcurrentHashMap<>();

    // режим "жду текст новой задачи"
    private enum BotState { IDLE, WAITING_NEW_TASK_TEXT }
    private final Map<Long, BotState> states = new ConcurrentHashMap<>();

    public TelegramBot(TelegramBotProperties properties,
                       TelegramClient telegramClient,
                       TaskApiClient taskApiClient,
                       BotKeyboardFactory keyboards,
                       BotMessageFormatter formatter) {
        this.properties = properties;
        this.telegramClient = telegramClient;
        this.taskApiClient = taskApiClient;
        this.keyboards = keyboards;
        this.formatter = formatter;
    }

    @Override
    public String getBotToken() {
        return properties.getToken();
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return this;
    }

    @Override
    public void consume(Update update) {
        if (update == null) return;

        // 1) Inline callback
        if (update.hasCallbackQuery()) {
            handleCallback(update.getCallbackQuery());
            return;
        }

        // 2) Message
        if (!update.hasMessage()) return;

        Message msg = update.getMessage();
        if (!msg.hasText()) return;

        String text = msg.getText().trim();
        Long chatId = msg.getChatId();
        Long telegramId = msg.getFrom().getId();

        text = normalize(text);

        try {
            // если ждём текст задачи — любое НЕ-командное сообщение считается задачей
            if (states.getOrDefault(chatId, BotState.IDLE) == BotState.WAITING_NEW_TASK_TEXT) {
                if (!text.startsWith("/")) {
                    handleNewTaskText(chatId, telegramId, text);
                    return;
                }
            }

            if ("/start".equals(text)) {
                handleStart(chatId, telegramId);
                return;
            }

            if ("/cancel".equals(text)) {
                states.put(chatId, BotState.IDLE);
                send(chatId, "Ок, отменил 👍", keyboards.mainKeyboard());
                return;
            }

            if (text.startsWith("/new")) {
                handleNew(chatId, telegramId, text);
                return;
            }

            if ("/tasks".equals(text)) {
                handleTasks(chatId, telegramId);
                return;
            }

            // Взрослый done: без цифры -> показываем inline список NEW задач
            if ("/done".equals(text)) {
                handleDonePickInline(chatId, telegramId);
                return;
            }

            // запасной текстовый /done 2
            if (text.startsWith("/done ")) {
                handleDoneByNumber(chatId, telegramId, text);
                return;
            }

            if ("/clear".equals(text)) {
                handleClearConfirmInline(chatId);
                return;
            }

            if ("/delete".equals(text)) {
                handleDeletePickInline(chatId, telegramId);
                return;
            }

            send(chatId, formatter.unknownCommand() + "\n\nДоступно: /new /tasks /done /delete /clear\nОтмена: /cancel",
                    keyboards.mainKeyboard());

        } catch (Exception e) {
            System.out.println("❌ Bot error: " + e.getMessage());
            send(chatId, formatter.error(), keyboards.mainKeyboard());
        }
    }

    // ===================== HANDLERS (message) =====================

    private void handleStart(Long chatId, Long telegramId) {
        taskApiClient.ensureUserExists(telegramId);
        send(chatId, formatter.welcome(), keyboards.mainKeyboard());
    }

    private void handleNew(Long chatId, Long telegramId, String text) {
        String title = text.replaceFirst("^/new\\s*", "").trim();

        // /new без текста (или кнопка New -> "/new")
        if (title.isBlank()) {
            states.put(chatId, BotState.WAITING_NEW_TASK_TEXT);
            send(chatId, formatter.askNewTask(), keyboards.mainKeyboard());
            return;
        }

        taskApiClient.ensureUserExists(telegramId);
        TaskResponse created = taskApiClient.createTask(telegramId, title);

        send(chatId, formatter.taskCreated(created.getTitle()), keyboards.mainKeyboard());
    }

    private void handleNewTaskText(Long chatId, Long telegramId, String title) {
        String clean = title.trim();
        if (clean.isBlank()) {
            send(chatId, formatter.askNewTask(), keyboards.mainKeyboard());
            return;
        }

        taskApiClient.ensureUserExists(telegramId);
        TaskResponse created = taskApiClient.createTask(telegramId, clean);

        states.put(chatId, BotState.IDLE);
        send(chatId, formatter.taskCreated(created.getTitle()), keyboards.mainKeyboard());
    }

    private void handleTasks(Long chatId, Long telegramId) {
        taskApiClient.ensureUserExists(telegramId);

        List<TaskResponse> tasks = taskApiClient.getTasks(telegramId);
        lastShownTasks.put(chatId, tasks);

        // обновим "память" для подтверждений
        rememberTitles(chatId, tasks);

        send(chatId, formatter.taskList(tasks), keyboards.mainKeyboard());
    }

    // запасной режим: /done 2 по номеру из /tasks
    private void handleDoneByNumber(Long chatId, Long telegramId, String text) {
        String numberStr = text.replaceFirst("^/done\\s*", "").trim();

        int index;
        try {
            index = Integer.parseInt(numberStr) - 1;
        } catch (NumberFormatException e) {
            send(chatId, "Номер должен быть числом 😄", keyboards.mainKeyboard());
            return;
        }

        List<TaskResponse> tasks = lastShownTasks.get(chatId);
        if (tasks == null || index < 0 || index >= tasks.size()) {
            send(chatId, "Сначала вызови /tasks", keyboards.mainKeyboard());
            return;
        }

        TaskResponse task = tasks.get(index);
        taskApiClient.markDone(telegramId, task.getId());

        task.setStatus(TaskStatus.DONE); // UX
        send(chatId, formatter.doneSuccess(task.getTitle()), keyboards.mainKeyboard());
    }

    // ===================== INLINE FLOWS (adult UX) =====================

    private void handleDonePickInline(Long chatId, Long telegramId) {
        List<TaskResponse> all = taskApiClient.getTasks(telegramId);

        // только NEW
        List<TaskResponse> active = new ArrayList<>();
        for (TaskResponse t : all) {
            if (t.getStatus() != TaskStatus.DONE) active.add(t);
        }

        // запомним заголовки
        rememberTitles(chatId, all);

        if (active.isEmpty()) {
            send(chatId, "🎉 Все задачи уже выполнены!", keyboards.mainKeyboard());
            return;
        }

        sendInline(chatId,
                formatter.askPickTaskToDone(),
                keyboards.pickDoneTaskKeyboard(active)
        );
    }

    private void handleClearConfirmInline(Long chatId) {
        sendInline(chatId,
                formatter.confirmClear(),
                keyboards.clearConfirmKeyboard()
        );
    }

    private void handleDeletePickInline(Long chatId, Long telegramId) {
        List<TaskResponse> tasks = taskApiClient.getTasks(telegramId);

        rememberTitles(chatId, tasks);

        if (tasks.isEmpty()) {
            send(chatId, "📭 У тебя нет задач для удаления.", keyboards.mainKeyboard());
            return;
        }

        sendInline(chatId,
                formatter.askPickTaskToDelete(),
                keyboards.pickDeleteTaskKeyboard(tasks)
        );
    }

    // ===================== CALLBACK HANDLER =====================

    private void handleCallback(CallbackQuery cq) {
        String data = cq.getData();

        Long chatId = cq.getMessage().getChatId();
        Integer messageId = cq.getMessage().getMessageId();
        Long telegramId = cq.getFrom().getId();

        try {
            answerCallback(cq, "Ок", false);

            // -------- DONE FLOW --------
            if (data.startsWith("DONE_PICK:")) {
                long taskId = Long.parseLong(data.substring("DONE_PICK:".length()));
                String title = titleOrFallback(chatId, taskId);

                editWithKb(chatId, messageId,
                        formatter.confirmDone(title),
                        keyboards.yesNoKeyboard("✅ Да", "❌ Нет",
                                "DONE_YES:" + taskId,
                                "DONE_NO:" + taskId)
                );
                return;
            }

            if (data.startsWith("DONE_YES:")) {
                long taskId = Long.parseLong(data.substring("DONE_YES:".length()));
                taskApiClient.markDone(telegramId, taskId);

                editTextOnly(chatId, messageId, "✅ Готово! Задача отмечена выполненной.");
                return;
            }

            if (data.startsWith("DONE_NO:") || "DONE_CANCEL".equals(data)) {
                editTextOnly(chatId, messageId, "Ок, отменил 👍");
                return;
            }

            // -------- CLEAR FLOW --------
            if ("CLEAR_YES".equals(data)) {
                taskApiClient.clearDoneTasks(telegramId);
                editTextOnly(chatId, messageId, formatter.clearSuccess());
                return;
            }

            if ("CLEAR_NO".equals(data)) {
                editTextOnly(chatId, messageId, "Ок, не удаляю 👍");
                return;
            }

            // -------- DELETE FLOW --------
            if (data.startsWith("DEL_PICK:")) {
                long taskId = Long.parseLong(data.substring("DEL_PICK:".length()));
                String title = titleOrFallback(chatId, taskId);

                editWithKb(chatId, messageId,
                        formatter.confirmDelete(title),
                        keyboards.yesNoKeyboard("🗑 Удалить", "❌ Отмена",
                                "DEL_YES:" + taskId,
                                "DEL_NO:" + taskId)
                );
                return;
            }

            if (data.startsWith("DEL_YES:")) {
                long taskId = Long.parseLong(data.substring("DEL_YES:".length()));
                taskApiClient.deleteTask(telegramId, taskId);

                editTextOnly(chatId, messageId, formatter.deleteSuccess());
                return;
            }

            if (data.startsWith("DEL_NO:") || "DEL_CANCEL".equals(data)) {
                editTextOnly(chatId, messageId, "Ок, не удаляю 👍");
                return;
            }

            editTextOnly(chatId, messageId, "🤷‍♂️ Не понял действие кнопки");

        } catch (Exception e) {
            System.out.println("❌ Callback error: " + e.getMessage());
            answerCallback(cq, "Ошибка 😕", true);
        }
    }

    // ===================== HELPERS =====================

    private void rememberTitles(Long chatId, List<TaskResponse> tasks) {
        Map<Long, String> map = taskTitlesByChat.computeIfAbsent(chatId, k -> new ConcurrentHashMap<>());
        for (TaskResponse t : tasks) {
            if (t.getId() != null && t.getTitle() != null) {
                map.put(t.getId(), t.getTitle());
            }
        }
    }

    private String titleOrFallback(Long chatId, Long taskId) {
        return taskTitlesByChat.getOrDefault(chatId, Map.of())
                .getOrDefault(taskId, "эта задача");
    }

    private String normalize(String text) {
        return switch (text) {
            case "📋 Tasks" -> "/tasks";
            case "🧹 Clear" -> "/clear";
            case "🆕 New" -> "/new";
            case "✅ Done" -> "/done";
            case "🗑 Delete" -> "/delete";
            default -> text;
        };
    }

    // ===================== SEND / EDIT =====================

    private void send(Long chatId, String text, ReplyKeyboardMarkup keyboard) {
        try {
            SendMessage msg = SendMessage.builder()
                    .chatId(chatId.toString())
                    .text(text)
                    .replyMarkup(keyboard)
                    .build();
            telegramClient.execute(msg);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    private void sendInline(Long chatId, String text, InlineKeyboardMarkup keyboard) {
        try {
            SendMessage msg = SendMessage.builder()
                    .chatId(chatId.toString())
                    .text(text)
                    .replyMarkup(keyboard)
                    .build();
            telegramClient.execute(msg);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    private void answerCallback(CallbackQuery cq, String text, boolean alert) {
        try {
            telegramClient.execute(AnswerCallbackQuery.builder()
                    .callbackQueryId(cq.getId())
                    .text(text)
                    .showAlert(alert)
                    .build());
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    private void editTextOnly(Long chatId, Integer messageId, String text) {
        try {
            telegramClient.execute(EditMessageText.builder()
                    .chatId(chatId.toString())
                    .messageId(messageId)
                    .text(text)
                    .build());
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    private void editWithKb(Long chatId, Integer messageId, String text, InlineKeyboardMarkup kb) {
        try {
            telegramClient.execute(EditMessageText.builder()
                    .chatId(chatId.toString())
                    .messageId(messageId)
                    .text(text)
                    .replyMarkup(kb)
                    .build());
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    @AfterBotRegistration
    public void afterRegistration(BotSession botSession) {
        System.out.println("✅ Registered bot running state is: " + botSession.isRunning());
    }
}
