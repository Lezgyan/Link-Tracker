package bot.service;

import bot.client.ScrapperHttpClient;
import bot.dto.AddLinkRequest;
import bot.dto.LinkResponse;
import bot.dto.ListLinksResponse;
import bot.dto.RemoveLinkRequest;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class TrackingService {
    private final ScrapperHttpClient scrapperHttpClient;

    public TrackingService(ScrapperHttpClient scrapperHttpClient) {
        this.scrapperHttpClient = scrapperHttpClient;
    }

    public void addTrackedLink(long chatId, String url) {
        AddLinkRequest request = new AddLinkRequest(url, List.of(), List.of());
        try {
            scrapperHttpClient.addLink(chatId, request);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean removeTrackedLink(long chatId, String url) {
        RemoveLinkRequest request = new RemoveLinkRequest(url);
        try {
            scrapperHttpClient.removeLink(chatId, request);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String> getTrackedLinks(long chatId) {
        try {
            ListLinksResponse response = scrapperHttpClient.getAllLinks(chatId);
            return response.links()
                .stream()
                .map(LinkResponse::url)
                .collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public void registerChat(long chatId) {
        try {
            scrapperHttpClient.registerChat(chatId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
