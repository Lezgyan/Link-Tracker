package bot.command;

import bot.service.TrackingService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.stereotype.Component;

@Component
public class StartCommand implements Command {

    private final TrackingService trackingService;

    public StartCommand(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @Override
    public String name() {
        return "/start";
    }

    @Override
    public boolean appliesTo(String text, Long chatId) {
        return text.equals(name());
    }

    @Override
    public void handle(Message message, TelegramBot bot) {
        long chatId = message.chat().id();
        trackingService.registerChat(chatId);
        bot.execute(new SendMessage(chatId, "Hello! I'm your awesome bot."));
    }
}
