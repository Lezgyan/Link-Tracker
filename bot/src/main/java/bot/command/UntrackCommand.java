package bot.command;

import bot.AllSessions;
import bot.model.State;
import bot.model.UserSession;
import bot.service.TrackingService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.stereotype.Component;

@Component
public class UntrackCommand implements Command {

    private final TrackingService trackingService;

    private final AllSessions allSessions;

    public UntrackCommand(TrackingService trackingService, AllSessions allSessions) {
        this.trackingService = trackingService;
        this.allSessions = allSessions;
    }

    @Override
    public String name() {
        return "/untrack";
    }

    @Override
    public boolean appliesTo(String text, Long chatId) {
        return text.startsWith(name()) || allSessions.getSession(chatId).state().equals(State.WAITING_FOR_UNTRACK);
    }

    @Override
    public void handle(Message message, TelegramBot bot) {
        long chatId = message.chat().id();
        String[] parts = message.text().split(" ", 2);
        UserSession session = allSessions.getSession(chatId);

        if (parts.length > 1) {
            boolean removed = trackingService.removeTrackedLink(chatId, parts[1]);
            String msg = removed
                ? "Ссылка удалена из отслеживания."
                : "Ссылка не найдена среди отслеживаемых.";
            session.state(State.IDLE);
            bot.execute(new SendMessage(chatId, msg));
        } else if (allSessions.getSession(chatId).state().equals(State.WAITING_FOR_UNTRACK)){
            boolean removed = trackingService.removeTrackedLink(chatId, parts[0]);
            String msg = removed
                ? "Ссылка удалена из отслеживания."
                : "Ссылка не найдена среди отслеживаемых.";
            session.state(State.IDLE);
            bot.execute(new SendMessage(chatId, msg));
        } else {
            session.state(State.WAITING_FOR_UNTRACK);
            bot.execute(new SendMessage(chatId, "Укажите ссылку для прекращения отслеживания."));
        }
    }
}
