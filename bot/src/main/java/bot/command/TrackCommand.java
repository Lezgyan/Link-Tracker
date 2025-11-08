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

public class TrackCommand implements Command {

    private final AllSessions allSessions;

    @Override
    public String name() {
        return "/track";
    }

    @Override
    public boolean appliesTo(String text, Long chatId) {
        return text.startsWith(name()) || allSessions.getSession(chatId).state().equals(State.WAITING_FOR_LINK);
    }

    @Override
    public void handle(Message message, TelegramBot bot) {
        long chatId = message.chat().id();
        String[] parts = message.text().split(" ", 2);

        UserSession session = allSessions.getSession(chatId);

        if (parts.length > 1) {
            session.link(parts[1]);
            session.state(State.WAITING_FOR_TAGS);
            bot.execute(new SendMessage(chatId, "Введите тэги (опционально)"));
        } else if (allSessions.getSession(chatId).state().equals(State.WAITING_FOR_LINK)) {
            session.link(parts[0]);
            session.state(State.WAITING_FOR_TAGS);
            bot.execute(new SendMessage(chatId, "Введите тэги (опционально)"));
        } else {
            session.state(State.WAITING_FOR_LINK);
            bot.execute(new SendMessage(chatId, "Пожалуйста, отправьте ссылку"));
        }
    }
}
