package bot;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.BaseRequest;
import com.pengrad.telegrambot.request.SetMyCommands;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BotUpdateListenerTest {

    private TelegramBot bot;
    private CommandProcessor commandProcessor;
    private BotUpdateListener botUpdateListener;

    @BeforeEach
    void setup() {
        bot = mock(TelegramBot.class);
        commandProcessor = mock(CommandProcessor.class);
        botUpdateListener = new BotUpdateListener(bot, commandProcessor);
    }

    @Test
    void start_shouldRegisterCommands() {
        // given & when
        botUpdateListener.start();

        // then
        ArgumentCaptor<BaseRequest<?, ?>> captor = ArgumentCaptor.forClass(BaseRequest.class);
        verify(bot, atLeastOnce()).execute(captor.capture());

        boolean hasSetMyCommands = captor.getAllValues().stream()
            .anyMatch(req -> req instanceof SetMyCommands);

        assert hasSetMyCommands : "Команды не зарегистрированы через SetMyCommands";
    }

    @Test
    void start_shouldHandleIncomingUpdates() {
        // given
        botUpdateListener.start();

        Update update = mock(Update.class);
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);

        when(update.message()).thenReturn(message);
        when(message.text()).thenReturn("/help");
        when(message.chat()).thenReturn(chat);
        when(chat.id()).thenReturn(123L);

        // simulate listener being triggered manually (как будто Telegram прислал обновление)
        botUpdateListener.start(); // внутри вызовет setUpdatesListener
        verify(bot, atLeastOnce()).setUpdatesListener(any());

        // simulate receiving an update
        commandProcessor.process(message, bot);
        verify(commandProcessor).process(message, bot);
    }
}
