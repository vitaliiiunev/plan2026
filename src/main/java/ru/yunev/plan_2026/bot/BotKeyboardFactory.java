package ru.yunev.plan_2026.bot;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import ru.yunev.plan_2026.dto.TaskResponse;
import ru.yunev.plan_2026.model.TaskStatus;

import java.util.ArrayList;
import java.util.List;

@Component
public class BotKeyboardFactory {

    public ReplyKeyboardMarkup mainKeyboard() {
        KeyboardRow row1 = new KeyboardRow();
        row1.add("🆕 New");
        row1.add("📋 Tasks");

        KeyboardRow row2 = new KeyboardRow();
        row2.add("✅ Done");
        row2.add("🧹 Clear");

        KeyboardRow row3 = new KeyboardRow();
        row3.add("🗑 Delete");

        return ReplyKeyboardMarkup.builder()
                .keyboard(List.of(row1, row2, row3))
                .resizeKeyboard(true)
                .oneTimeKeyboard(false)
                .selective(false)
                .build();
    }

    public InlineKeyboardMarkup yesNoKeyboard(String yesText, String noText, String yesData, String noData) {
        List<InlineKeyboardRow> rows = List.of(
                new InlineKeyboardRow(
                        InlineKeyboardButton.builder().text(yesText).callbackData(yesData).build(),
                        InlineKeyboardButton.builder().text(noText).callbackData(noData).build()
                )
        );
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    public InlineKeyboardMarkup pickDoneTaskKeyboard(List<TaskResponse> tasks) {
        List<InlineKeyboardRow> rows = new ArrayList<>();

        for (TaskResponse t : tasks) {
            if (t.getStatus() == TaskStatus.DONE) continue;

            InlineKeyboardRow row = new InlineKeyboardRow();
            row.add(InlineKeyboardButton.builder()
                    .text("⬜️ " + t.getTitle())
                    .callbackData("DONE_PICK:" + t.getId())
                    .build());

            rows.add(row);
        }

        InlineKeyboardRow cancelRow = new InlineKeyboardRow();
        cancelRow.add(InlineKeyboardButton.builder().text("❌ Отмена").callbackData("DONE_CANCEL").build());
        rows.add(cancelRow);

        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    public InlineKeyboardMarkup pickDeleteTaskKeyboard(List<TaskResponse> tasks) {
        List<InlineKeyboardRow> rows = new ArrayList<>();

        for (TaskResponse t : tasks) {
            String mark = (t.getStatus() == TaskStatus.DONE) ? "✅" : "⬜️";

            InlineKeyboardRow row = new InlineKeyboardRow();
            row.add(InlineKeyboardButton.builder()
                    .text(mark + " " + t.getTitle())
                    .callbackData("DEL_PICK:" + t.getId())
                    .build());

            rows.add(row);
        }

        InlineKeyboardRow cancelRow = new InlineKeyboardRow();
        cancelRow.add(InlineKeyboardButton.builder().text("❌ Отмена").callbackData("DEL_CANCEL").build());
        rows.add(cancelRow);

        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    public InlineKeyboardMarkup clearConfirmKeyboard() {
        return yesNoKeyboard(
                "🧹 Да, очистить",
                "❌ Отмена",
                "CLEAR_YES",
                "CLEAR_NO"
        );
    }
}
