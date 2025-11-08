package bot.command;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;

public interface Command {
    String name();

    boolean appliesTo(String text, Long chatId);


    void handle(Message message, TelegramBot bot);
}
