package bot.command;

import bot.AllSessions;
import bot.model.State;
import bot.model.UserSession;
import bot.service.TrackingService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import static bot.model.State.IDLE;

@Component
@RequiredArgsConstructor
public class WaitFilters implements Command {

    private final AllSessions allSessions;

    private final TrackingService trackingService;

    @Override
    public String name() {
        return null;
    }

    @Override
    public boolean appliesTo(String text, Long chatId) {
        return allSessions.getSession(chatId).state().equals(State.WAITING_FOR_FILTERS);
    }

    @Override
    public void handle(Message message, TelegramBot bot) {
        Long chatId = message.chat().id();
        UserSession session = allSessions.getSession(chatId);

        session.filters(message.text());
        trackingService.addTrackedLink(chatId, session.link());
        bot.execute(new SendMessage(chatId, "Трек создан с параметрами:\nСсылка: " + session.link() +
            "\nТэги: " + session.tags() +
            "\nФильтры: " + session.filters()));
        session.state(IDLE);
    }
}
