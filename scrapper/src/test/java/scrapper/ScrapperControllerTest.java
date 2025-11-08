package scrapper;


import scrapper.controller.ScrapperController;
import scrapper.dto.AddLinkRequest;
import scrapper.dto.LinkResponse;
import scrapper.dto.ListLinksResponse;
import scrapper.dto.RemoveLinkRequest;
import scrapper.service.ScrapperService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ScrapperControllerTest {

    private ScrapperService scrapperService;
    private ScrapperController controller;

    @BeforeEach
    void setUp() {
        scrapperService = mock(ScrapperService.class);
        controller = new ScrapperController(scrapperService);
    }

    @Test
    void registerChat_returnsOk() {
        Long chatId = 123L;

        ResponseEntity<?> response = controller.registerChat(chatId);

        verify(scrapperService).registerChat(chatId);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void deleteChat_returnsOk() {
        Long chatId = 456L;

        ResponseEntity<?> response = controller.deleteChat(chatId);

        verify(scrapperService).deleteChat(chatId);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void getAllLinks_returnsListLinksResponse() {
        Long chatId = 789L;
        ListLinksResponse expected = new ListLinksResponse(List.of(), 0);

        when(scrapperService.getLinks(chatId)).thenReturn(expected);

        ResponseEntity<ListLinksResponse> response = controller.getAllLinks(chatId);

        verify(scrapperService).getLinks(chatId);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
    }

    @Test
    void addLink_returnsLinkResponse() {
        Long chatId = 101L;
        AddLinkRequest request = new AddLinkRequest("https://github.com", List.of(), List.of());
        LinkResponse expected = new LinkResponse(1L, request.link(), request.tags(), request.filters());

        when(scrapperService.addLink(chatId, request)).thenReturn(expected);

        ResponseEntity<LinkResponse> response = controller.addLink(chatId, request);

        verify(scrapperService).addLink(chatId, request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
    }

    @Test
    void removeLink_found_returnsLinkResponse() {
        Long chatId = 202L;
        RemoveLinkRequest request = new RemoveLinkRequest("https://stackoverflow.com");
        LinkResponse expected = new LinkResponse(2L, request.link(), List.of(), List.of());

        when(scrapperService.removeLink(chatId, request)).thenReturn(expected);

        ResponseEntity<LinkResponse> response = controller.removeLink(chatId, request);

        verify(scrapperService).removeLink(chatId, request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
    }

    @Test
    void removeLink_notFound_returns404() {
        Long chatId = 303L;
        RemoveLinkRequest request = new RemoveLinkRequest("https://nonexistent.com");

        when(scrapperService.removeLink(chatId, request)).thenReturn(null);

        ResponseEntity<LinkResponse> response = controller.removeLink(chatId, request);

        verify(scrapperService).removeLink(chatId, request);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
