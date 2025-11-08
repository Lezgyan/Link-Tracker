package scrapper;

import scrapper.service.TrackingService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrackingServiceTest {

    private TrackingService trackingService;

    @BeforeEach
    void setUp() {
        trackingService = new TrackingService();
    }

    @Test
    void getTrackedLinks_emptyInitially() {
        Long chatId = 1L;
        List<String> links = trackingService.getTrackedLinks(chatId);
        assertNotNull(links);
        assertTrue(links.isEmpty());
    }

    @Test
    void addTrackedLink_successfullyAddsLink() {
        Long chatId = 2L;
        String link = "https://github.com/test/repo";

        trackingService.addTrackedLink(chatId, link);

        List<String> links = trackingService.getTrackedLinks(chatId);
        assertEquals(1, links.size());
        assertEquals(link, links.get(0));
    }

    @Test
    void addTrackedLink_multipleLinks() {
        Long chatId = 3L;
        String link1 = "https://example.com/1";
        String link2 = "https://example.com/2";

        trackingService.addTrackedLink(chatId, link1);
        trackingService.addTrackedLink(chatId, link2);

        List<String> links = trackingService.getTrackedLinks(chatId);
        assertEquals(2, links.size());
        assertTrue(links.contains(link1));
        assertTrue(links.contains(link2));
    }

    @Test
    void removeTrackedLink_successfullyRemovesLink() {
        Long chatId = 4L;
        String link = "https://remove.me";

        trackingService.addTrackedLink(chatId, link);
        boolean removed = trackingService.removeTrackedLink(chatId, link);

        assertTrue(removed);
        List<String> links = trackingService.getTrackedLinks(chatId);
        assertFalse(links.contains(link));
    }

    @Test
    void removeTrackedLink_linkNotPresent() {
        Long chatId = 5L;
        String link = "https://missing.link";

        boolean removed = trackingService.removeTrackedLink(chatId, link);
        assertFalse(removed);
    }

    @Test
    void removeTrackedLink_chatNotPresent() {
        Long nonExistentChatId = 999L;
        boolean removed = trackingService.removeTrackedLink(nonExistentChatId, "https://does.not.exist");
        assertFalse(removed);
    }
}
