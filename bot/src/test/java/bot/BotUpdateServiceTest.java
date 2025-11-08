package bot;

import bot.dto.LinkUpdate;
import bot.service.BotUpdateService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class BotUpdateServiceTest {

    private TelegramBot telegramBot;
    private BotUpdateService botUpdateService;

    @BeforeEach
    void setUp() {
        telegramBot = mock(TelegramBot.class);
        botUpdateService = new BotUpdateService(telegramBot);
    }

    @Test
    void processUpdate_sendsMessagesToAllChats() {
        // Given
        List<Long> chatIds = List.of(111L, 222L, 333L);
        LinkUpdate update = new LinkUpdate(
            1L,
            "https://github.com/octocat/Hello-World",
            "Новое обновление в репозитории",
            chatIds
        );

        // When
        botUpdateService.processUpdate(update);

        // Then
        ArgumentCaptor<SendMessage> captor = ArgumentCaptor.forClass(SendMessage.class);
        verify(telegramBot, times(3)).execute(captor.capture());

        List<SendMessage> sentMessages = captor.getAllValues();
        for (int i = 0; i < chatIds.size(); i++) {
            SendMessage msg = sentMessages.get(i);
            assertEquals(chatIds.get(i), msg.getParameters().get("chat_id"));
            String text = (String) msg.getParameters().get("text");
            assertTrue(text.contains("URL: https://github.com/octocat/Hello-World"));
            assertTrue(text.contains("Описание: Новое обновление в репозитории"));
        }
    }
}
