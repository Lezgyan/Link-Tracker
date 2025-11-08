package scrapper.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class TrackingService {
    private final Map<Long, List<String>> trackedLinks = new HashMap<>();

    public List<String> getTrackedLinks(Long chatId) {
        return trackedLinks.getOrDefault(chatId, new ArrayList<>());
    }

    public void addTrackedLink(Long chatId, String link) {
        trackedLinks.computeIfAbsent(chatId, k -> new ArrayList<>()).add(link);
    }

    public boolean removeTrackedLink(Long chatId, String link) {
        List<String> links = trackedLinks.getOrDefault(chatId, new ArrayList<>());
        return links.remove(link);
    }
}
