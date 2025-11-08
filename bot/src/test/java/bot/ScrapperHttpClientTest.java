package bot;

import bot.client.ScrapperHttpClient;
import bot.dto.LinkResponse;
import bot.dto.ListLinksResponse;
import bot.dto.RemoveLinkRequest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClient.RequestHeadersSpec;
import org.springframework.web.client.RestClient.ResponseSpec;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ScrapperHttpClientTest {

    private RestClient restClient;
    private ScrapperHttpClient scrapperHttpClient;

    @BeforeEach
    void setUp() {
        restClient = mock(RestClient.class);
        RestClient.Builder builder = mock(RestClient.Builder.class);

        when(builder.baseUrl(anyString())).thenReturn(builder);
        when(builder.build()).thenReturn(restClient);

        scrapperHttpClient = new ScrapperHttpClient(builder);
    }

    @Test
    void registerChat_success() {
        RestClient.RequestBodyUriSpec postSpec = mock(RestClient.RequestBodyUriSpec.class);
        RequestHeadersSpec<?> headersSpec = mock(RequestHeadersSpec.class);
        when(restClient.post()).thenReturn(postSpec);
        when(postSpec.uri("/tg-chat/{id}", 123L)).thenReturn(postSpec);
        when(postSpec.retrieve()).thenReturn(mock(ResponseSpec.class));

        assertDoesNotThrow(() -> scrapperHttpClient.registerChat(123L));
    }

    @Test
    void registerChat_error() {
        RestClient.RequestBodyUriSpec postSpec = mock(RestClient.RequestBodyUriSpec.class);
        ResponseSpec responseSpec = mock(ResponseSpec.class);

        when(restClient.post()).thenReturn(postSpec);
        when(postSpec.uri("/tg-chat/{id}", 123L)).thenReturn(postSpec);
        when(postSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenThrow(HttpClientErrorException.BadRequest.class);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> scrapperHttpClient.registerChat(123L));
        assertTrue(ex.getMessage().contains("Ошибка регистрации чата"));
    }

    @Test
    void getAllLinks_success() {

        RestClient.RequestHeadersUriSpec getSpec = mock(RestClient.RequestHeadersUriSpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

        ListLinksResponse expectedResponse = new ListLinksResponse(List.of(new LinkResponse(1L, "a", List.of(), List.of())), 3); // конструктор по умолчанию

        when(restClient.get()).thenReturn(getSpec);
        when(getSpec.uri("/links")).thenReturn(getSpec);
        when(getSpec.header("Tg-Chat-Id", "123")).thenReturn(getSpec);
        when(getSpec.header("Accept", "application/json")).thenReturn(getSpec);
        when(getSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(ListLinksResponse.class)).thenReturn(expectedResponse);

        ListLinksResponse response = scrapperHttpClient.getAllLinks(123L);
        assertSame(expectedResponse, response);
    }

    @Test
    void removeLink_error() {

        HttpClientErrorException simulatedError = new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Bad Request");


        when(restClient.method(HttpMethod.DELETE)).thenThrow(simulatedError);

        RemoveLinkRequest request = new RemoveLinkRequest("https://github.com/octocat/Hello-World");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> scrapperHttpClient.removeLink(123L, request));


        assertTrue(ex.getCause() instanceof HttpClientErrorException);
        HttpClientErrorException cause = (HttpClientErrorException) ex.getCause();
        assertEquals(HttpStatus.BAD_REQUEST, cause.getStatusCode());
        assertTrue(ex.getMessage().contains("Ошибка удаления ссылки"));
    }
}
