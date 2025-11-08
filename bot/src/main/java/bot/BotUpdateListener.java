package bot;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.botcommandscope.BotCommandScopeDefault;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;


@Component
public class BotUpdateListener {
    private final TelegramBot bot;
    private final CommandProcessor commandProcessor;

    public BotUpdateListener(TelegramBot bot, CommandProcessor commandProcessor) {
        this.bot = bot;
        this.commandProcessor = commandProcessor;
    }

    @PostConstruct
    public void start() {
        registerCommands();

        bot.setUpdatesListener(updates -> {
            for (Update update : updates) {
                if (update.message() != null && update.message().text() != null) {
                    commandProcessor.process(update.message(), bot);
                }
            }
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
    }

    private void registerCommands() {
        BotCommand[] commands = {
            new BotCommand("/start", "Регистрация пользователя"),
            new BotCommand("/help", "Список доступных команд"),
            new BotCommand("/track", "Начать отслеживание"),
            new BotCommand("/untrack", "Прекратить отслеживание"),
            new BotCommand("/list", "Показать отслеживаемые ссылки")
        };
        bot.execute(new SetMyCommands(commands).scope(new BotCommandScopeDefault()));
    }
}
