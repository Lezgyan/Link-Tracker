package scrapper;


import scrapper.config.ScrapperConfig;
import scrapper.dto.LinkUpdate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BotUpdateSenderTest {

    private RestClient restClient;
    private RestClient.RequestBodyUriSpec postSpec;
    private RestClient.ResponseSpec responseSpec;

    private BotUpdateSender botUpdateSender;

    @BeforeEach
    void setUp() {

        RestClient.Builder builder = mock(RestClient.Builder.class);
        restClient = mock(RestClient.class);
        postSpec = mock(RestClient.RequestBodyUriSpec.class);
        responseSpec = mock(RestClient.ResponseSpec.class);

        when(builder.baseUrl(anyString())).thenReturn(builder);
        when(builder.defaultHeader(anyString(), anyString())).thenReturn(builder);
        when(builder.build()).thenReturn(restClient);

        ScrapperConfig config = new ScrapperConfig("token", new ScrapperConfig.StackOverflowCredentials("key", "access"), "http://localhost:8080");

        botUpdateSender = new BotUpdateSender(builder, config);
    }

    @Test
    void sendUpdate_success() {
        LinkUpdate update = new LinkUpdate(1L, "http://example.com", "desc", List.of(123L));

        when(restClient.post()).thenReturn(postSpec);
        when(postSpec.uri("/updates")).thenReturn(postSpec);
        when(postSpec.body(update)).thenReturn(postSpec);
        when(postSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(null); // void return

        botUpdateSender.sendUpdate(update);

        verify(restClient).post();
        verify(postSpec).uri("/updates");
        verify(postSpec).body(update);
        verify(postSpec).retrieve();
        verify(responseSpec).toBodilessEntity();
    }

    @Test
    void sendUpdate_exception_logged() {
        LinkUpdate update = new LinkUpdate(2L, "http://error.com", "error", List.of(456L));

        when(restClient.post()).thenReturn(postSpec);
        when(postSpec.uri("/updates")).thenReturn(postSpec);
        when(postSpec.body(update)).thenReturn(postSpec);
        when(postSpec.retrieve()).thenThrow(new RestClientException("Connection error"));

        botUpdateSender.sendUpdate(update);

        verify(restClient).post();
        verify(postSpec).uri("/updates");
        verify(postSpec).body(update);
        verify(postSpec).retrieve();
    }
}
