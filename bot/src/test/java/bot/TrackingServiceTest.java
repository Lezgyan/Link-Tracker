package bot;

import bot.client.ScrapperHttpClient;
import bot.dto.AddLinkRequest;
import bot.dto.LinkResponse;
import bot.dto.ListLinksResponse;
import bot.dto.RemoveLinkRequest;
import bot.service.TrackingService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class TrackingServiceTest {

    private ScrapperHttpClient scrapperHttpClient;
    private TrackingService trackingService;

    @BeforeEach
    void setUp() {
        scrapperHttpClient = mock(ScrapperHttpClient.class);
        trackingService = new TrackingService(scrapperHttpClient);
    }

    @Test
    void addTrackedLink_callsScrapperHttpClient() throws Exception {
        long chatId = 123L;
        String url = "https://github.com/octocat/Hello-World";

        trackingService.addTrackedLink(chatId, url);

        verify(scrapperHttpClient, times(1)).addLink(eq(chatId), any(AddLinkRequest.class));
    }

    @Test
    void removeTrackedLink_success_returnsTrue() throws Exception {
        long chatId = 123L;
        String url = "https://github.com/octocat/Hello-World";

        LinkResponse response = new LinkResponse(1L, "a", List.of(), List.of());
        when(scrapperHttpClient.removeLink(eq(chatId), any(RemoveLinkRequest.class))).thenReturn(response);

        boolean result = trackingService.removeTrackedLink(chatId, url);
        assertTrue(result);
        verify(scrapperHttpClient).removeLink(eq(chatId), any(RemoveLinkRequest.class));
    }

    @Test
    void removeTrackedLink_failure_returnsFalse() throws Exception {
        long chatId = 123L;
        String url = "https://github.com/octocat/Hello-World";

        when(scrapperHttpClient.removeLink(eq(chatId), any(RemoveLinkRequest.class)))
            .thenThrow(new RuntimeException("Ошибка удаления"));

        boolean result = trackingService.removeTrackedLink(chatId, url);
        assertFalse(result);
    }

    @Test
    void getTrackedLinks_returnsListOfUrls() throws Exception {
        long chatId = 123L;

        List<LinkResponse> links = List.of(
            new LinkResponse(1L, "https://github.com/octocat/Hello-World", List.of(), List.of()),
            new LinkResponse(2L, "https://stackoverflow.com/questions/12345", List.of(), List.of())
        );
        ListLinksResponse mockResponse = new ListLinksResponse(links, links.size());

        when(scrapperHttpClient.getAllLinks(chatId)).thenReturn(mockResponse);

        List<String> result = trackingService.getTrackedLinks(chatId);

        assertEquals(2, result.size());
        assertTrue(result.contains("https://github.com/octocat/Hello-World"));
        assertTrue(result.contains("https://stackoverflow.com/questions/12345"));
    }

    @Test
    void getTrackedLinks_exception_returnsEmptyList() throws Exception {
        long chatId = 123L;

        when(scrapperHttpClient.getAllLinks(chatId)).thenThrow(new RuntimeException("Ошибка получения"));

        List<String> result = trackingService.getTrackedLinks(chatId);
        assertTrue(result.isEmpty());
    }

    @Test
    void registerChat_callsScrapperHttpClient() throws Exception {
        long chatId = 123L;

        trackingService.registerChat(chatId);

        verify(scrapperHttpClient).registerChat(chatId);
    }
}
