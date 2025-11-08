package bot.client;

import bot.dto.AddLinkRequest;
import bot.dto.LinkResponse;
import bot.dto.ListLinksResponse;
import bot.dto.RemoveLinkRequest;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Service
public class ScrapperHttpClient {
    private final RestClient restClient;

    public ScrapperHttpClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
            .baseUrl("http://localhost:8081")
            .build();
    }

    public void registerChat(long chatId) {
        try {
            restClient.post()
                .uri("/tg-chat/{id}", chatId)
                .retrieve()
                .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw new RuntimeException("Ошибка регистрации чата: " + e.getStatusCode(), e);
        }
    }

    public void deleteChat(long chatId) {
        try {
            restClient.delete()
                .uri("/tg-chat/{id}", chatId)
                .retrieve()
                .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw new RuntimeException("Ошибка удаления чата: " + e.getStatusCode(), e);
        }
    }

    public ListLinksResponse getAllLinks(long tgChatId) {
        try {
            return restClient.get()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(tgChatId))
                .header("Accept", "application/json")
                .retrieve()
                .body(ListLinksResponse.class);
        } catch (HttpClientErrorException e) {
            throw new RuntimeException("Ошибка получения ссылок: " + e.getStatusCode(), e);
        }
    }

    public LinkResponse addLink(long tgChatId, AddLinkRequest request) {
        try {
            return restClient.post()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(tgChatId))
                .body(request)
                .retrieve()
                .body(LinkResponse.class);
        } catch (HttpClientErrorException e) {
            throw new RuntimeException("Ошибка добавления ссылки: " + e.getStatusCode(), e);
        }
    }

    public LinkResponse removeLink(long tgChatId, RemoveLinkRequest request) {
        try {
            return restClient.method(HttpMethod.DELETE)
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(tgChatId))
                .body(request)
                .retrieve()
                .body(LinkResponse.class);
        } catch (HttpClientErrorException e) {
            throw new RuntimeException("Ошибка удаления ссылки: " + e.getStatusCode(), e);
        }
    }
}

