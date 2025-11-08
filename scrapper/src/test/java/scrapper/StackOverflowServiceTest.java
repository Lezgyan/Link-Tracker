package scrapper;


import scrapper.config.ScrapperConfig;
import scrapper.dto.Question;
import scrapper.dto.StackOverflowResponse;
import scrapper.service.StackOverflowService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StackOverflowServiceTest {

    private RestClient restClient;
    private StackOverflowService service;


    @SuppressWarnings("rawtypes")
    private RestClient.RequestHeadersUriSpec uriSpec;

    private RestClient.ResponseSpec responseSpec;
    private ScrapperConfig config;

    @BeforeEach
    void setUp() {

        ScrapperConfig.StackOverflowCredentials credentials =
            new ScrapperConfig.StackOverflowCredentials("fake-key", "fake-token");

        config = mock(ScrapperConfig.class);
        when(config.stackOverflow()).thenReturn(credentials);

        RestClient.Builder builder = mock(RestClient.Builder.class);
        restClient = mock(RestClient.class);
        uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        responseSpec = mock(RestClient.ResponseSpec.class);

        when(builder.baseUrl(anyString())).thenReturn(builder);
        when(builder.build()).thenReturn(restClient);

        service = new StackOverflowService(builder, config);
    }

    @Test
    void fetchQuestion_success() {
        String questionId = "12345";

        StackOverflowResponse mockResponse = new StackOverflowResponse(List.of(
            new Question("Test Title", "https://stackoverflow.com/q/123", 1700000000L))
        );

        when(restClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(uriSpec);
        when(uriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(StackOverflowResponse.class)).thenReturn(mockResponse);

        StackOverflowResponse result = service.fetchQuestion(questionId);

        assertNotNull(result);
        assertEquals(1, result.items().size());
        assertEquals("Test Title", result.items().get(0).title());

        verify(restClient).get();
        verify(uriSpec).uri(contains(questionId));
        verify(uriSpec).retrieve();
        verify(responseSpec).body(StackOverflowResponse.class);
    }

    @Test
    void fetchQuestion_error_returnsNull() {
        String questionId = "invalid";

        when(restClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(uriSpec);
        when(uriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(StackOverflowResponse.class)).thenThrow(new RuntimeException("API Failure"));

        StackOverflowResponse result = service.fetchQuestion(questionId);

        assertNull(result);
        verify(restClient).get();
        verify(uriSpec).uri(contains(questionId));
        verify(uriSpec).retrieve();
        verify(responseSpec).body(StackOverflowResponse.class);
    }
}

