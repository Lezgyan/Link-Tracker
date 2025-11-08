package scrapper;

import scrapper.config.ScrapperConfig;
import scrapper.dto.LinkUpdate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@Slf4j
public class BotUpdateSender {

    private final RestClient restClient;

    public BotUpdateSender(RestClient.Builder restClientBuilder, ScrapperConfig scrapperConfig) {
        this.restClient = restClientBuilder
            .baseUrl(scrapperConfig.botUrl())
            .defaultHeader("Content-Type", "application/json")
            .build();
    }

    public void sendUpdate(LinkUpdate update) {
        try {
            restClient.post()
                .uri("/updates")
                .body(update)
                .retrieve()
                .toBodilessEntity();

            log.debug("Обновление отправлено в Bot: {}", update);

        } catch (RestClientException e) {
            log.error("Ошибка при отправке обновления в Bot: {}", e.getMessage());
        }
    }
}
