package scrapper;


import scrapper.db.InMemoryStorage;
import scrapper.dto.AddLinkRequest;
import scrapper.dto.LinkInfo;
import scrapper.dto.LinkResponse;
import scrapper.dto.ListLinksResponse;
import scrapper.dto.RemoveLinkRequest;
import scrapper.service.ScrapperService;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ScrapperServiceTest {

    private InMemoryStorage storage;
    private ScrapperService service;

    @BeforeEach
    void setUp() {
        storage = mock(InMemoryStorage.class);
        service = new ScrapperService(storage);
    }

    @Test
    void registerChat_callsStorage() {
        Long chatId = 1L;

        service.registerChat(chatId);

        verify(storage).registerChat(chatId);
    }

    @Test
    void deleteChat_callsStorage() {
        Long chatId = 2L;

        service.deleteChat(chatId);

        verify(storage).deleteChat(chatId);
    }

    @Test
    void getLinks_withExistingLinks_returnsResponses() {
        Long chatId = 3L;
        LinkInfo link1 = new LinkInfo(1L, "https://a.com", List.of("tag1"), List.of("filter1"));
        LinkInfo link2 = new LinkInfo(2L, "https://b.com", List.of("tag2"), List.of("filter2"));
        Set<LinkInfo> storedLinks = Set.of(link1, link2);

        when(storage.getLinks(chatId)).thenReturn(storedLinks);

        ListLinksResponse response = service.getLinks(chatId);

        assertEquals(2, response.size());
        List<String> links = response.links()
            .stream()
            .map(LinkResponse::url)
            .toList();

        assertTrue(links.contains("https://a.com"));
        assertTrue(links.contains("https://b.com"));

        verify(storage).getLinks(chatId);
    }

    @Test
    void getLinks_emptyList_returnsEmptyResponse() {
        Long chatId = 4L;
        when(storage.getLinks(chatId)).thenReturn(Set.of());

        ListLinksResponse response = service.getLinks(chatId);

        assertNotNull(response);
        assertEquals(0, response.size());
        assertTrue(response.links().isEmpty());

        verify(storage).getLinks(chatId);
    }

    @Test
    void addLink_returnsLinkResponse() {
        Long chatId = 5L;
        AddLinkRequest req = new AddLinkRequest("https://c.com", List.of("tag"), List.of("filter"));
        LinkInfo storedLink = new LinkInfo(10L, req.link(), req.tags(), req.filters());

        when(storage.addLink(chatId, req.link(), req.tags(), req.filters())).thenReturn(storedLink);

        LinkResponse response = service.addLink(chatId, req);

        assertNotNull(response);
        assertEquals(10L, response.id());
        assertEquals("https://c.com", response.url());
        assertEquals(req.tags(), response.tags());

        verify(storage).addLink(chatId, req.link(), req.tags(), req.filters());
    }

    @Test
    void removeLink_found_returnsLinkResponse() {
        Long chatId = 6L;
        RemoveLinkRequest req = new RemoveLinkRequest("https://d.com");
        LinkInfo storedLink = new LinkInfo(20L, req.link(), List.of(), List.of());

        when(storage.removeLink(chatId, req.link())).thenReturn(storedLink);

        LinkResponse response = service.removeLink(chatId, req);

        assertNotNull(response);
        assertEquals(20L, response.id());
        assertEquals("https://d.com", response.url());

        verify(storage).removeLink(chatId, req.link());
    }

    @Test
    void removeLink_notFound_returnsNull() {
        Long chatId = 7L;
        RemoveLinkRequest req = new RemoveLinkRequest("https://notfound.com");

        when(storage.removeLink(chatId, req.link())).thenReturn(null);

        LinkResponse response = service.removeLink(chatId, req);

        assertNull(response);
        verify(storage).removeLink(chatId, req.link());
    }
}
