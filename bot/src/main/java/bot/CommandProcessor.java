package bot;

import bot.command.Command;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CommandProcessor {

    private final List<Command> commands;


    public CommandProcessor(List<Command> commands) {
        this.commands = commands;
    }

    public void process(Message message, TelegramBot bot) {
        String text = message.text();
        Long chatId = message.chat().id();
        for (Command command : commands) {
            if (command.appliesTo(text, chatId)) {
                command.handle(message, bot);
                return;
            }
        }

        bot.execute(new SendMessage(message.chat().id(), "Я тебя не понимаю! Говори по-русски!!!"));
    }
}
