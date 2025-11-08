package scrapper.service;

import scrapper.dto.StackOverflowResponse;
import scrapper.config.ScrapperConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@Slf4j
public class StackOverflowService {

    private final RestClient restClient;
    private final ScrapperConfig.StackOverflowCredentials credentials;

    public StackOverflowService(RestClient.Builder restClientBuilder, ScrapperConfig scrapperConfig) {
        this.credentials = scrapperConfig.stackOverflow();
        this.restClient = restClientBuilder
            .baseUrl("https://api.stackexchange.com/2.3")
            .build();
    }

    public StackOverflowResponse fetchQuestion(String questionId) {
        try {
            String uri = String.format("/questions/%s?site=stackoverflow&key=%s",
                questionId, credentials.key());


            StackOverflowResponse response = restClient.get()
                .uri(uri)
                .retrieve()
                .body(StackOverflowResponse.class);

            log.debug("Получен вопрос StackOverflow: {}", response);
            return response;

        } catch (Exception e) {
            log.error("Ошибка при запросе вопроса StackOverflow (ID {}): {}", questionId, e.getMessage());
            return null;
        }
    }
}
