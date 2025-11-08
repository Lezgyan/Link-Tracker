package scrapper;

import scrapper.db.InMemoryStorage;
import scrapper.dto.LinkInfo;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryStorageTest {

    private InMemoryStorage storage;

    @BeforeEach
    void setUp() {
        storage = new InMemoryStorage();
    }

    @Test
    void registerChat_createsEntry() {
        Long chatId = 1L;
        storage.registerChat(chatId);

        Set<LinkInfo> links = storage.getLinks(chatId);
        assertNotNull(links);
        assertEquals(0, links.size());
    }

    @Test
    void deleteChat_removesChat() {
        Long chatId = 2L;
        storage.registerChat(chatId);
        storage.addLink(chatId, "https://example.com", List.of(), List.of());

        storage.deleteChat(chatId);
        assertTrue(storage.getLinks(chatId).isEmpty());
    }

    @Test
    void addLink_assignsIdAndStores() {
        Long chatId = 3L;
        storage.registerChat(chatId);
        LinkInfo link = storage.addLink(chatId, "https://github.com", List.of("tag"), List.of("filter"));

        assertNotNull(link);
        assertEquals(1L, link.id());
        assertEquals("https://github.com", link.url());

        Set<LinkInfo> links = storage.getLinks(chatId);
        assertEquals(1, links.size());
    }

    @Test
    void removeLink_existingUrl_removesAndReturnsLink() {
        Long chatId = 4L;
        String url = "https://stackoverflow.com";
        storage.registerChat(chatId);
        storage.addLink(chatId, url, List.of(), List.of());

        LinkInfo removed = storage.removeLink(chatId, url);
        assertNotNull(removed);
        assertEquals(url, removed.url());

        assertTrue(storage.getLinks(chatId).isEmpty());
    }

    @Test
    void removeLink_nonExistingUrl_returnsNull() {
        Long chatId = 5L;
        storage.registerChat(chatId);
        storage.addLink(chatId, "https://some.com", List.of(), List.of());

        LinkInfo result = storage.removeLink(chatId, "https://not-found.com");
        assertNull(result);
    }

    @Test
    void getAllLinksForCheck_returnsAllChatLinkPairs() {
        storage.registerChat(10L);
        storage.registerChat(20L);

        storage.addLink(10L, "https://a.com", List.of(), List.of());
        storage.addLink(20L, "https://b.com", List.of(), List.of());

        List<Map.Entry<Long, LinkInfo>> result = storage.getAllLinksForCheck();

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(e -> e.getKey().equals(10L)));
        assertTrue(result.stream().anyMatch(e -> e.getKey().equals(20L)));
    }

    @Test
    void getChatsTrackingUrl_returnsCorrectChatIds() {
        String url = "https://trackme.com";

        storage.registerChat(1L);
        storage.registerChat(2L);
        storage.addLink(1L, url, List.of(), List.of());
        storage.addLink(2L, "https://other.com", List.of(), List.of());

        List<Long> trackingChats = storage.getChatsTrackingUrl(url);

        assertEquals(1, trackingChats.size());
        assertTrue(trackingChats.contains(1L));
    }

    @Test
    void addLink_assignsIdAndStoresDuplicates() {
        Long chatId = 3L;
        storage.registerChat(chatId);
        LinkInfo link1 = storage.addLink(chatId, "https://github.com", List.of("tag"), List.of("filter"));
        LinkInfo link2 = storage.addLink(chatId, "https://github.com", List.of("tag"), List.of("filter"));


        Set<LinkInfo> links = storage.getLinks(chatId);
        assertEquals(1, links.size());

        assertTrue(links.contains(link1));
    }
}

