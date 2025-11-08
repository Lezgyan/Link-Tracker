package scrapper;

import scrapper.dto.LinkUpdate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

public class BotApiClient {
    private final RestClient restClient;
    @Value("${app.bot-url}")
    private String baseUrl = "https://api.example.com";

    public BotApiClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    public void sendUpdate(LinkUpdate linkUpdate) {
        try {
            restClient.post()
                    .uri(baseUrl + "/updates")
                    .body(linkUpdate)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            handleError(e);
        } catch (RestClientException e) {
            throw new RuntimeException("Ошибка при отправке запроса", e);
        }
    }

    private void handleError(HttpClientErrorException e) {
        if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
            ProblemDetail problemDetail = e.getResponseBodyAs(ProblemDetail.class);
            throw new RuntimeException("Ошибка 400: " + problemDetail);
        } else {
            throw new RuntimeException("HTTP ошибка: " + e.getStatusCode(), e);
        }
    }
}
