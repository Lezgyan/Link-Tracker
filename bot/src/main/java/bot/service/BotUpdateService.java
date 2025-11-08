package bot.service;

import bot.dto.LinkUpdate;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.stereotype.Service;

@Service
public class BotUpdateService {

    private final TelegramBot telegramBot;

    public BotUpdateService(TelegramBot telegramBot) {
        this.telegramBot = telegramBot;
    }

    private void sendMessage(Long chatId, String message) {
        telegramBot.execute(new SendMessage(chatId, message));
    }

    public void processUpdate(LinkUpdate linkUpdate) {
        for (Long chatId : linkUpdate.tgChatIds()) {
            String message = "Новое обновление по ссылке:\n" +
                "URL: " + linkUpdate.url() + "\n" +
                "Описание: " + linkUpdate.description();
            sendMessage(chatId, message);
        }
    }
}
