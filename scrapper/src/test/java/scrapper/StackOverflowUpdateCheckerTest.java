package scrapper;

import scrapper.checker.StackOverflowUpdateChecker;
import scrapper.db.InMemoryStorage;
import scrapper.dto.LinkInfo;
import scrapper.dto.LinkUpdate;
import scrapper.dto.Question;
import scrapper.dto.StackOverflowResponse;
import scrapper.service.StackOverflowService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StackOverflowUpdateCheckerTest {

    private InMemoryStorage storage;
    private StackOverflowService stackOverflowService;
    private BotUpdateSender botUpdateSender;
    private StackOverflowUpdateChecker checker;

    @BeforeEach
    void setUp() {
        storage = mock(InMemoryStorage.class);
        stackOverflowService = mock(StackOverflowService.class);
        botUpdateSender = mock(BotUpdateSender.class);

        checker = new StackOverflowUpdateChecker(storage, stackOverflowService, botUpdateSender);
    }

    @Test
    void checkForUpdates_shouldSendUpdate() {

        LinkInfo linkInfo = new LinkInfo(1L,
            "https://stackoverflow.com/questions/12345678/sample-question",
            List.of(), List.of());
        linkInfo.lastChecked(Instant.ofEpochSecond(1000)); // старая дата

        Map.Entry<Long, LinkInfo> entry = Map.entry(123L, linkInfo);
        when(storage.getAllLinksForCheck()).thenReturn(List.of(entry));
        when(storage.getChatsTrackingUrl(linkInfo.url())).thenReturn(List.of(123L));

        Question question = new Question("Test Question", linkInfo.url(), 2000L);
        StackOverflowResponse response = new StackOverflowResponse(List.of(question));
        when(stackOverflowService.fetchQuestion("12345678")).thenReturn(response);


        checker.checkForUpdates();


        ArgumentCaptor<LinkUpdate> captor = ArgumentCaptor.forClass(LinkUpdate.class);
        verify(botUpdateSender).sendUpdate(captor.capture());

        LinkUpdate update = captor.getValue();
        assertEquals(linkInfo.id(), update.id());
        assertEquals(linkInfo.url(), update.url());
        assertEquals("2000", Instant.parse(update.description()).getEpochSecond() + "");
        assertEquals(List.of(123L), update.tgChatIds());

        assertEquals(2000L, linkInfo.lastChecked().getEpochSecond());
    }

    @Test
    void checkForUpdates_noUpdateNeeded() {
        // Дано: ссылка уже с новой датой
        LinkInfo linkInfo = new LinkInfo(2L,
            "https://stackoverflow.com/questions/99999999/no-update",
            List.of(), List.of());
        linkInfo.lastChecked(Instant.ofEpochSecond(2000));

        Map.Entry<Long, LinkInfo> entry = Map.entry(456L, linkInfo);
        when(storage.getAllLinksForCheck()).thenReturn(List.of(entry));

        Question question = new Question("No Update", linkInfo.url(), 2000L);
        StackOverflowResponse response = new StackOverflowResponse(List.of(question));
        when(stackOverflowService.fetchQuestion("99999999")).thenReturn(response);

        // Действие
        checker.checkForUpdates();

        // Проверка: бот не отправлял обновлений
        verify(botUpdateSender, never()).sendUpdate(any());
        assertEquals(2000L, linkInfo.lastChecked().getEpochSecond());
    }

    @Test
    void checkForUpdates_invalidUrl() {
        LinkInfo linkInfo = new LinkInfo(3L, "invalid-url", List.of(), List.of());
        Map.Entry<Long, LinkInfo> entry = Map.entry(789L, linkInfo);
        when(storage.getAllLinksForCheck()).thenReturn(List.of(entry));

        // Действие
        checker.checkForUpdates();

        verify(stackOverflowService, never()).fetchQuestion(any());
        verify(botUpdateSender, never()).sendUpdate(any());
    }

    @Test
    void checkForUpdates_nullResponse() {
        LinkInfo linkInfo = new LinkInfo(4L,
            "https://stackoverflow.com/questions/33333333/no-data",
            List.of(), List.of());
        linkInfo.lastChecked(Instant.ofEpochSecond(5000));

        Map.Entry<Long, LinkInfo> entry = Map.entry(321L, linkInfo);
        when(storage.getAllLinksForCheck()).thenReturn(List.of(entry));

        when(stackOverflowService.fetchQuestion("33333333")).thenReturn(null);

        checker.checkForUpdates();

        verify(botUpdateSender, never()).sendUpdate(any());
    }
}
