package bot.command;


import bot.AllSessions;
import bot.model.State;
import bot.model.UserSession;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WaitTags implements Command {

    private final AllSessions allSessions;


    @Override
    public String name() {
        return null;
    }

    @Override
    public boolean appliesTo(String text, Long chatId) {
        return allSessions.getSession(chatId).state().equals(State.WAITING_FOR_TAGS);
    }

    @Override
    public void handle(Message message, TelegramBot bot) {
        Long chatId = message.chat().id();
        UserSession session = allSessions.getSession(chatId);

        session.tags(message.text());
        session.state(State.WAITING_FOR_FILTERS);
        bot.execute(new SendMessage(chatId, "Настройте фильтры (опционально)"));
    }
}
