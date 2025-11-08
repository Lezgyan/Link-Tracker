package bot.command;


import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.stereotype.Component;

@Component
public class HelpCommand implements Command {

    @Override
    public String name() {
        return "/help";
    }

    @Override
    public boolean appliesTo(String text, Long chatId) {
        return text.equals(name());
    }

    @Override
    public void handle(Message message, TelegramBot bot) {
        String helpText = """
                📋 Список доступных команд:
                /start — регистрация пользователя.
                /help — вывод списка доступных команд.
                /track — начать отслеживание ссылки.
                /untrack — прекратить отслеживание ссылки.
                /list — показать список отслеживаемых ссылок.
                """;
        bot.execute(new SendMessage(message.chat().id(), helpText));
    }
}
