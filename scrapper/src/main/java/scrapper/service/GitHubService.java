package scrapper.service;

import scrapper.dto.RepositoryInfo;
import scrapper.config.ScrapperConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@Slf4j
public class GitHubService {

    private final RestClient restClient;

    public GitHubService(RestClient.Builder restClientBuilder, ScrapperConfig config) {
        this.restClient = restClientBuilder
            .defaultHeader("Authorization", "token " + config.githubToken())
            .defaultHeader("Accept", "application/vnd.github+json")
            .build();
    }

    public RepositoryInfo fetchRepositoryInfo(String url) {
        try {
            return restClient.get()
                .uri(url)
                .retrieve()
                .body(RepositoryInfo.class);

        } catch (Exception e) {
            log.error("Ошибка запроса к GitHub: " + e.getMessage());
            return null;
        }
    }
}

