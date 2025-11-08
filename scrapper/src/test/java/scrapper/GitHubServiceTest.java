package scrapper;

import scrapper.config.ScrapperConfig;
import scrapper.dto.RepositoryInfo;
import scrapper.service.GitHubService;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GitHubServiceTest {

    private RestClient restClient;
    private GitHubService gitHubService;
    private RestClient.RequestHeadersUriSpec getSpec;
    private RestClient.ResponseSpec responseSpec;

    @BeforeEach
    void setUp() {

        RestClient.Builder builder = mock(RestClient.Builder.class);
        restClient = mock(RestClient.class);
        getSpec = mock(RestClient.RequestHeadersUriSpec.class);
        responseSpec = mock(RestClient.ResponseSpec.class);

        when(builder.defaultHeader(anyString(), anyString())).thenReturn(builder);
        when(builder.build()).thenReturn(restClient);

        ScrapperConfig config = new ScrapperConfig("fake-token", new ScrapperConfig.StackOverflowCredentials("key", "access"), "http://bot-url");

        gitHubService = new GitHubService(builder, config);
    }

    @Test
    void fetchRepositoryInfo_success() {
        String apiUrl = "https://api.github.com/repos/octocat/Hello-World";
        RepositoryInfo expectedInfo = new RepositoryInfo();
        expectedInfo.updatedAt(Instant.parse("2024-01-01T00:00:00Z"));

        when(restClient.get()).thenReturn(getSpec);
        when(getSpec.uri(apiUrl)).thenReturn(getSpec);
        when(getSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(RepositoryInfo.class)).thenReturn(expectedInfo);

        RepositoryInfo result = gitHubService.fetchRepositoryInfo(apiUrl);

        assertNotNull(result);
        assertEquals(Instant.parse("2024-01-01T00:00:00Z"), result.updatedAt());
        verify(restClient).get();
        verify(getSpec).uri(apiUrl);
        verify(getSpec).retrieve();
    }

    @Test
    void fetchRepositoryInfo_error_returnsNull() {
        String apiUrl = "https://api.github.com/repos/octocat/Hello-World";

        when(restClient.get()).thenReturn(getSpec);
        when(getSpec.uri(apiUrl)).thenReturn(getSpec);
        when(getSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(RepositoryInfo.class)).thenThrow(new RuntimeException("GitHub error"));

        RepositoryInfo result = gitHubService.fetchRepositoryInfo(apiUrl);

        assertNull(result);
        verify(restClient).get();
        verify(getSpec).uri(apiUrl);
        verify(getSpec).retrieve();
    }
}

