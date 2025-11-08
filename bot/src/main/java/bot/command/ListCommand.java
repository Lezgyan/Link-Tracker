package bot.command;


import bot.service.TrackingService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ListCommand implements Command {

    private final TrackingService trackingService;

    public ListCommand(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @Override
    public String name() {
        return "/list";
    }

    @Override
    public boolean appliesTo(String text, Long chatId) {
        return text.equals(name());
    }

    @Override
    public void handle(Message message, TelegramBot bot) {
        long chatId = message.chat().id();
        List<String> links = trackingService.getTrackedLinks(chatId);

        if (links.isEmpty()) {
            bot.execute(new SendMessage(chatId, "Нет отслеживаемых ссылок."));
        } else {
            StringBuilder sb = new StringBuilder("📋 Отслеживаемые ссылки:\n");
            links.forEach(link -> sb.append("- ").append(link).append("\n"));
            bot.execute(new SendMessage(chatId, sb.toString()));
        }
    }
}
